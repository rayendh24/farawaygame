package service.network

import edu.udo.cs.sopra.ntf.*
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
    private lateinit var hostClient: NetworkClient
    private lateinit var guestClient: NetworkClient

    companion object {
        const val NETWORK_SERVER = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"
        const val NETWORK_SECRET = "SoFarAway"
    }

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
        networkServiceGuest.joinGame(
            NETWORK_SERVER,
            NETWORK_SECRET,
            sessionID,
            "Guest"
        )
        hostClient = checkNotNull(networkServiceHost.currentClient)
        guestClient = checkNotNull(networkServiceGuest.currentClient)
    }

    /**
     * Initializes both clients' games
     */
    private fun initGames(isAdvanced: Boolean) {
        initConnections()
        waitForCondition { networkServiceHost.connectionState == ConnectionState.WAITING_FOR_GUESTS }
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.LOCAL, PlayerType.REMOTE),
            listOf(null, null),
            isAdvanced
        )
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.WAITING_FOR_INIT }
        waitForCondition { rootServiceGuest.currentGame != null }
    }

    /**
     * Tests if [NetworkService.hostGame] and [NetworkService.joinGame] works properly with two players
     */
    @Test
    fun hostGameAndJoinGameWorksProperly() {
        initConnections()

        assertNotNull(hostClient)
        assertNotNull(guestClient)
        assertNotEquals(hostClient, guestClient)
        assertEquals(ConnectionState.WAITING_FOR_HOST_CONFIRMATION, networkServiceHost.connectionState)
        assertEquals(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION, networkServiceGuest.connectionState)
    }

    /**
     * Tests if [NetworkService.hostGame] and [NetworkService.joinGame] fails if they are already connected to a game
     */
//    @Test
//    fun hostGameAndJoinGameFailsIfAlreadyConnected() {
//        networkServiceHost.setConnectionState(ConnectionState.CONNECTED)
//        networkServiceGuest.setConnectionState(ConnectionState.CONNECTED)
//
//        assertFailsWith<IllegalStateException> {
//            networkServiceHost.hostGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Host")
//            networkServiceGuest.joinGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Guest")
//        }
//    }

    /**
     * Tests if [NetworkService.disconnect] resets the connection state
     */
    @Test
    fun disconnectResetsState() {
        initConnections()
        networkServiceGuest.disconnect()
        networkServiceHost.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkServiceHost.connectionState)
        assertEquals(ConnectionState.DISCONNECTED, networkServiceGuest.connectionState)
    }

    /**
     * Tests if [NetworkService.startHostedGame] and [NetworkService.startJoinedGame] works properly with two players
     */
    @Test
    fun startHostedGameAndStartJoinedGameWorksProperly() {
        initGames(false)

        val hostGame = assertNotNull(rootServiceHost.currentGame)
        val guestGame = assertNotNull(rootServiceGuest.currentGame)
        assertNotEquals(hostGame, guestGame)
        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkServiceHost.connectionState)
        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkServiceGuest.connectionState)
    }

    /**
     * Tests if [NetworkService.startHostedGame] fails if host is not in correct state
     */
//    @Test
//    fun startHostedGameFailsIfNotWaitingForGuests() {
//        initConnections()
//        assertFailsWith<IllegalStateException> {
//            networkServiceHost.startHostedGame(
//                players = listOf("Host", "Guest"),
//                playerTypes = listOf(PlayerType.LOCAL, PlayerType.REMOTE),
//                botDifficulties = listOf(null, null),
//                advancedHandCards = false
//            )
//        }
//        assertNull(rootServiceHost.currentGame)
//    }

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
        waitForCondition { guestState.players[0].hand.size == 3 && hostState.players[1].hand.size == 3 }

        val hostP1Hand = hostState.players[0].hand.map { it.id }.toList()
        val guestP1Hand = guestState.players[0].hand.map { it.id }.toList()
        assertEquals(hostP1Hand, guestP1Hand)
        val hostP2Hand = hostState.players[1].hand.map { it.id }.toList()
        val guestP2Hand = guestState.players[1].hand.map { it.id }.toList()
        assertEquals(hostP2Hand, guestP2Hand)
    }

    /**
     * Tests if [NetworkService.sendSelectedStartingHand] fails when in the wrong state
     */
//    @Test
//    fun sendSelectedStartingHandFailsInWrongState() {
//        initGames(true)
//
//        val hostGame = checkNotNull(rootServiceHost.currentGame)
//        val hostState = checkNotNull(hostGame.currentState)
//        val guestGame = assertNotNull(rootServiceGuest.currentGame)
//        val guestState = checkNotNull(guestGame.currentState)
//
//        networkServiceHost.setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
//        val selectedCards = hostState.players[0].hand.take(3)
//        assertFailsWith<IllegalArgumentException> {
//            networkServiceHost.sendSelectedStartingHand(selectedCards)
//            networkServiceGuest.sendSelectedStartingHand(selectedCards)
//        }
//        assertEquals(5, hostState.players[0].hand.size)
//        assertEquals(5, guestState.players[0].hand.size)
//    }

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
        hostState.phase = Phase.SELECT_CARDS
        val guestSelectedCard = guestState.players[1].hand.removeFirst()
        guestState.phase = Phase.SELECT_CARDS
        networkServiceHost.sendSelectedRegionCard(hostSelectedCard)
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD }
        Thread.sleep(3000)
        hostState.currentPlayer = 1
        println(hostState.currentPlayer)
        networkServiceGuest.sendSelectedRegionCard(guestSelectedCard)
        waitForCondition { networkServiceHost.connectionState == ConnectionState.PLAYING_PHASE_TWO }

        assertEquals(2, hostState.players[0].hand.size)
        val hostStateHand = hostState.players[0].hand.map { it.id }.toList()
        val guestStateHand = guestState.players[0].hand.map { it.id }.toList()
        assertEquals(hostStateHand, guestStateHand)
    }

    /**
     * Tests if [NetworkService.sendSelectedRegionCard] fails when in the wrong state
     */
//    @Test
//    fun sendSelectedRegionCardFailsInWrongState() {
//        initGames(false)
//
//        val hostGame = checkNotNull(rootServiceHost.currentGame)
//        val hostState = checkNotNull(hostGame.currentState)
//        val guestGame = assertNotNull(rootServiceGuest.currentGame)
//        val guestState = checkNotNull(guestGame.currentState)
//
//        // wrong state
//        networkServiceHost.setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
//        networkServiceGuest.setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
//        val selectedCard = hostState.players[0].hand[0]
//        assertFailsWith<IllegalArgumentException> {
//            networkServiceHost.sendSelectedRegionCard(selectedCard)
//            networkServiceGuest.sendSelectedRegionCard(selectedCard)
//        }
//        assertEquals(3, hostState.players[0].hand.size)
//        assertEquals(3, guestState.players[0].hand.size)
//    }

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
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.PLAYING_PHASE_TWO }
        hostState.currentPlayer = 1
        val guestSelectedCard = guestState.availableRegionCards[0]
        networkServiceGuest.sendOnPhaseTwo(null, guestSelectedCard)
        guestState.players[1].hand.add(guestSelectedCard)
        waitForCondition { networkServiceHost.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD }

        assertEquals(3, hostState.players[0].hand.size)
        val hostP1Hand = hostState.players[0].hand.map { it.id }.toList()
        val guestP1Hand = guestState.players[0].hand.map { it.id }.toList()
        assertEquals(hostP1Hand, guestP1Hand)
    }

    /**
     * Tests if [NetworkService.sendOnPhaseTwo] fails when in the wrong state
     */
//    @Test
//    fun sendOnPhaseTwoFailsInWrongState() {
//        initGames(false)
//
//        val hostGame = checkNotNull(rootServiceHost.currentGame)
//        val hostState = checkNotNull(hostGame.currentState)
//        val guestGame = assertNotNull(rootServiceGuest.currentGame)
//        val guestState = checkNotNull(guestGame.currentState)
//
//        hostState.players[0].hand.removeFirst()
//        guestState.players[0].hand.removeFirst()
//        val selectedCard = hostState.availableRegionCards[0]
//        assertFailsWith<IllegalArgumentException> {
//            networkServiceHost.sendOnPhaseTwo(null, selectedCard)
//            networkServiceGuest.sendOnPhaseTwo(null, selectedCard)
//        }
//        assertEquals(2, hostState.players[0].hand.size)
//        assertEquals(2, guestState.players[0].hand.size)
//    }

    /**
     * busy waiting for the game represented by this [RootService] to reach the desired network [state].
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param state the desired network state to reach
     * @param timeout maximum milliseconds to wait (default: 5000)
     *
     * @throws IllegalStateException if desired state is not reached within the [timeout]
     */
    private fun waitForCondition(timeout: Int = 10000, condition: () -> Boolean) {
        var timePassed = 0
        while (timePassed < timeout) {
            if (condition())
                return
            else {
                Thread.sleep(100)
                timePassed += 100
            }
        }
        error("Condition is not achieved after waiting $timeout ms")
    }
}