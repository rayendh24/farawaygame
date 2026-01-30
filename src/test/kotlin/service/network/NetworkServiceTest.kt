package service.network

import service.RootService
import kotlin.test.*
import entity.*
import java.util.UUID

/**
 * Class that provides test cases for [NetworkService]. It will connect to Sopra BGW-Net server twice
 * and send messages through that server.
 */
class NetworkServiceTest {
    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest: RootService
    private lateinit var networkServiceHost: NetworkService
    private lateinit var networkServiceGuest: NetworkService

    /** This function sets up the necessary objects to use in tests. This function runs before
     * every single test, hence the @BeforeTest tag
     */
    @BeforeTest
    fun setup() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()
        networkServiceHost = NetworkService(rootServiceHost)
        networkServiceGuest = NetworkService(rootServiceGuest)
    }

    /**
     * Initialize both connections and clients
     */
    private fun initConnections() {
        val sessionID = "testID-${UUID.randomUUID()}"
        networkServiceHost.hostGame(
            NETWORK_SERVER,
            NETWORK_SECRET,
            sessionID,
            "Host"
        )
        waitForState(networkServiceHost, ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
        waitForState(networkServiceHost, ConnectionState.WAITING_FOR_GUESTS)
        networkServiceGuest.joinGame(
            NETWORK_SERVER,
            NETWORK_SECRET,
            sessionID,
            "Guest"
        )
        waitForState(networkServiceGuest, ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    }

    /**
     * Initializes both clients' games
     */
    private fun initGames(isAdvanced: Boolean) {
        initConnections()
        waitForState(networkServiceGuest, ConnectionState.WAITING_FOR_INIT)
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.LOCAL, PlayerType.REMOTE),
            listOf(null, null),
            isAdvanced
        )
        if (isAdvanced) {
            waitForState(networkServiceHost, ConnectionState.SELECT_ADVANCED_MODE_CARDS)
            waitForState(networkServiceGuest, ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            waitForState(networkServiceHost, ConnectionState.PLAYING_SELECT_REGION_CARD)
            waitForState(networkServiceGuest, ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        }

    }

    /**
     * Tests if [NetworkService.hostGame] and [NetworkService.joinGame] works properly with two players
     */
    @Test
    fun hostGameAndJoinGameWorksProperly() {
        initConnections()

        assertNotNull(networkServiceHost.currentClient)
        assertNotNull(networkServiceGuest.currentClient)
    }

    /**
     * Tests if [NetworkService.hostGame] and [NetworkService.joinGame] fails if they are already connected to a game
     */
    @Test
    fun hostGameAndJoinGameFailsIfAlreadyConnected() {
        networkServiceHost.setConnectionState(ConnectionState.CONNECTED)
        networkServiceGuest.setConnectionState(ConnectionState.CONNECTED)

        assertFailsWith<IllegalStateException> {
            networkServiceHost.hostGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Host")
            networkServiceGuest.joinGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Guest")
        }
    }

    /**
     * Tests if [NetworkService.disconnect] resets the clients
     */
    @Test
    fun disconnectResetsClients() {
        initConnections()
        networkServiceGuest.disconnect()
        networkServiceHost.disconnect()

        waitForState(networkServiceHost, ConnectionState.DISCONNECTED)
        waitForState(networkServiceGuest, ConnectionState.DISCONNECTED)

        assertNull(networkServiceHost.currentClient)
        assertNull(networkServiceGuest.currentClient)

    }

    /**
     * Tests if [NetworkService.startHostedGame] and [NetworkService.startJoinedGame] works properly with two players
     */
    @Test
    fun startHostedGameAndStartJoinedGameWorksProperly() {
        initGames(false)

        val hostGame = assertNotNull(rootServiceHost.currentGame)
        val guestGame = assertNotNull(rootServiceGuest.currentGame)
        assertPlayerStacksEqual(hostGame.currentState!!.players[0], guestGame.currentState!!.players[0])
        assertPlayerStacksEqual(hostGame.currentState!!.players[1], guestGame.currentState!!.players[1])
    }

    /**
     * Tests if sending and receiving selected starting hand between clients work properly
     */
    @Test
    fun sendAndReceiveSelectedStartingHandWorks() {
        initGames(true)

        val hostGame = checkNotNull(rootServiceHost.currentGame)
        val hostState = checkNotNull(hostGame.currentState)
        val guestGame = assertNotNull(rootServiceGuest.currentGame)
        val guestState = checkNotNull(guestGame.currentState)

        hostState.players[0].hand.removeAt(4)
        hostState.players[0].hand.removeAt(3)
        guestState.players[1].hand.removeAt(4)
        guestState.players[1].hand.removeAt(3)
        networkServiceHost.sendSelectedStartingHand(hostState.players[0].hand)
        networkServiceGuest.sendSelectedStartingHand(guestState.players[1].hand)
        waitForState(networkServiceGuest, ConnectionState.PLAYING_SELECT_REGION_CARD)
        waitForState(networkServiceHost, ConnectionState.PLAYING_WAITING_FOR_OPPONENT)

        assertPlayerStacksEqual(hostState.players[0], guestState.players[0])
        assertPlayerStacksEqual(hostState.players[1], guestState.players[1])
    }

    /**
     * Tests if sending and receiving selected region cards between clients work
     */
    @Test
    fun sendAndReceiveSelectedRegionCardWorks() {
        initGames(false)

        val hostGame = checkNotNull(rootServiceHost.currentGame)
        val hostState = checkNotNull(hostGame.currentState)
        val guestGame = assertNotNull(rootServiceGuest.currentGame)
        val guestState = checkNotNull(guestGame.currentState)

        val hostSelectedCard = hostState.players[0].hand.removeFirst()
        hostState.players[0].playedRegionCards.add(hostSelectedCard)
        val guestSelectedCard = guestState.players[1].hand.removeFirst()
        guestState.players[1].playedRegionCards.add(guestSelectedCard)
        networkServiceHost.sendSelectedRegionCard(hostSelectedCard)
        waitForState(networkServiceGuest, ConnectionState.PLAYING_SELECT_REGION_CARD)
        hostState.currentPlayer = 1
        networkServiceGuest.sendSelectedRegionCard(guestSelectedCard)
        waitForState(networkServiceHost, ConnectionState.PLAYING_PHASE_TWO)

        assertPlayerStacksEqual(hostState.players[0], guestState.players[0])
        assertPlayerStacksEqual(hostState.players[1], guestState.players[1])
    }

    /**
     * Tests if sending and receiving on phase two between clients work
     */
    @Test
    fun sendAndReceiveOnPhaseTwoWorksProperly() {
        initGames(false)

        val hostGame = checkNotNull(rootServiceHost.currentGame)
        val hostState = checkNotNull(hostGame.currentState)
        val guestGame = assertNotNull(rootServiceGuest.currentGame)
        val guestState = checkNotNull(guestGame.currentState)

        // fake setup
        hostState.players[0].hand.removeFirst()
        hostState.players[1].hand.removeFirst()
        hostState.phase = Phase.SELECT_CARDS
        guestState.players[0].hand.removeFirst()
        guestState.players[1].hand.removeFirst()
        guestState.phase = Phase.SELECT_CARDS

        networkServiceHost.setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        val hostSelectedCard = hostState.availableRegionCards[0]
        networkServiceHost.sendOnPhaseTwo(null, hostSelectedCard)
        hostState.players[0].hand.add(hostSelectedCard)
        waitForState(networkServiceGuest, ConnectionState.PLAYING_PHASE_TWO)
        hostState.currentPlayer = 1
        val guestSelectedCard = guestState.availableRegionCards[0]
        networkServiceGuest.sendOnPhaseTwo(null, guestSelectedCard)
        guestState.players[1].hand.add(guestSelectedCard)
        waitForState(networkServiceHost, ConnectionState.PLAYING_SELECT_REGION_CARD)

        assertPlayerStacksEqual(hostState.players[0], guestState.players[0])
        assertPlayerStacksEqual(hostState.players[1], guestState.players[1])
    }

    /**
     * Assert that all stacks of two players are equal. They may be from different games (and thus hold different
     * objects for the equal, but not same, cards).
     *
     * @param player1 the one player
     * @param player2 the other player
     *
     */
    private fun assertPlayerStacksEqual(player1: Player, player2: Player) {
        assertEquals(
            player1.hand.map { it.id }.toList(),
            player2.hand.map { it.id }.toList()
        )
        assertEquals(
            player1.playedRegionCards.map { it.id }.toList(),
            player2.playedRegionCards.map { it.id }.toList()
        )
        assertEquals(
            player1.playedSanctuaryCards.map { it.id }.toList(),
            player2.playedSanctuaryCards.map { it.id }.toList()
        )
    }

    /**
     * busy waiting for the game represented by this [RootService] to reach the desired network [state].
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param state the desired network state to reach
     * @param timeout maximum milliseconds to wait (default: 30000)
     *
     * @throws IllegalStateException if desired state is not reached within the [timeout]
     */
    private fun waitForState(networkService: NetworkService, state: ConnectionState, timeout: Int = 30000) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (networkService.connectionState == state)
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Did not arrive at state $state after waiting $timeout ms")
    }

    /**
     * BGW-Net server used by clients and the network secret. The tests might not work if it is not up to date.
     */
    companion object {
        const val NETWORK_SERVER = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"
        const val NETWORK_SECRET = "SoFarAway"
    }
}