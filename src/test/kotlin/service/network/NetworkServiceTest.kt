package service.network

import service.RootService
import kotlin.test.*
import entity.*
import java.util.UUID

/**
 * Class that provides test cases for [NetworkService]. It will connect to SoPra BGW-Net server twice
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
     * TODO auf was warten wir ? Wie können wir das überprüfen das wir weitermachen können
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
        waitForCondition(5000) {
            networkServiceHost.currentClient != null && networkServiceGuest.currentClient != null
        }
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
        val guestSelectedCard = guestState.players[1].hand.removeFirst()
        networkServiceHost.sendSelectedRegionCard(hostSelectedCard)
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD }
        hostState.currentPlayer = 1
        guestState.phase = Phase.SELECT_CARDS
        networkServiceGuest.sendSelectedRegionCard(guestSelectedCard)
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.PLAYING_PHASE_TWO }

        assertEquals(2, hostState.players[0].hand.size)
        val hostStateHand = hostState.players[0].hand.map { it.id }.toList()
        val guestStateHand = guestState.players[0].hand.map { it.id }.toList()
        assertEquals(hostStateHand, guestStateHand)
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
        waitForCondition { networkServiceGuest.connectionState == ConnectionState.PLAYING_PHASE_TWO }
        hostState.currentPlayer = 1
        val guestSelectedCard = guestState.availableRegionCards[0]
        networkServiceGuest.sendOnPhaseTwo(null, guestSelectedCard)
        guestState.players[1].hand.add(guestSelectedCard)
        waitForCondition { networkServiceHost.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT }

        assertEquals(3, hostState.players[0].hand.size)
        val hostP1Hand = hostState.players[0].hand.map { it.id }.toList()
        val guestP1Hand = guestState.players[0].hand.map { it.id }.toList()
        assertEquals(hostP1Hand, guestP1Hand)
    }


    /**
     * Busy waiting for the game represented by this function to reach the desired condition.
     * Polls the desired state every 100 ms until the [timeout] is reached.
     *
     * This is a simplification hack for testing purposes, so that tests can be linearized on
     * a single thread.
     *
     * @param timeout maximum milliseconds to wait (default: 30000)
     * @param condition the desired condition to reach
     *
     * @throws IllegalStateException if condition is not reached within the [timeout]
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
        // helpful snapshot:
        val snapshot = """
        timeout $timeout ms: host state = ${networkServiceHost.connectionState},
        guest state = ${networkServiceGuest.connectionState},
        host client = ${networkServiceHost.currentClient},
        guest client = ${networkServiceGuest.currentClient}
        """.trimIndent()
        error("Condition is not achieved after waiting $timeout ms\n$snapshot")
    }
}