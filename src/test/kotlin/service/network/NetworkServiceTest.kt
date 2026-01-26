package service.network

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import service.RootService
import kotlin.test.*
import entity.*
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.BeforeAll
import service.CardDTO
import service.toEntity
import java.io.File
import java.util.UUID

class NetworkServiceTest {
    private lateinit var rootServiceHost: RootService
    private lateinit var rootServiceGuest: RootService
    private lateinit var networkServiceHost: NetworkService
    private lateinit var networkServiceGuest: NetworkService
    private lateinit var hostClient: NetworkClient
    private lateinit var guestClient: NetworkClient
    private lateinit var testRegionCard1: RegionCard
    private lateinit var testRegionCard2: RegionCard
    private lateinit var testRegionCard3: RegionCard
    private lateinit var initMessage: InitMessage
    private lateinit var players: List<Pair<String, List<Int>>>
    private lateinit var drawStack: List<Int>
    private lateinit var sanctuaryStack: List<Int>

    companion object {
        const val NETWORK_SERVER = "sopra.cs.tu-dortmund.de:80/bgw-net/connect"
        const val NETWORK_SECRET = "SoFarAway"

        /**
         * This contains all the cards from the imported JSON file
         */
        private lateinit var cards : List<CardDTO>

        /**
         * This function loads the cards from a JSON file before our tests
         */
        @JvmStatic
        @BeforeAll
        fun loadCards() {
            val jsonString = File("src/main/resources/faraway_cards_v2.json").readText()
            cards = Json.decodeFromString(jsonString)
        }
    }

    @BeforeTest
    fun setup() {
        rootServiceHost = RootService()
        rootServiceGuest = RootService()
        networkServiceHost = NetworkService(rootServiceHost)
        networkServiceGuest = NetworkService(rootServiceGuest)
        players = listOf(Pair("Host",listOf(0,1,2)), Pair("Guest",listOf(3,4,5)))
        drawStack = (6..67).toList()
        sanctuaryStack = (68..112).toList()
        initMessage = InitMessage(players, drawStack, sanctuaryStack, false)
        testRegionCard1 = cards[0].toEntity() as RegionCard
        testRegionCard2 = cards[1].toEntity() as RegionCard
        testRegionCard3 = cards[2].toEntity() as RegionCard

    }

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

    @Test
    fun hostGameAndJoinGameWorksProperly() {
        initConnections()

        assertNotNull(networkServiceHost.currentClient)
        assertNotNull(networkServiceGuest.currentClient)
        assertEquals(ConnectionState.WAITING_FOR_HOST_CONFIRMATION, networkServiceHost.connectionState)
        assertEquals(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION, networkServiceGuest.connectionState)
    }

    @Test
    fun hostGameAndJoinGameFailsIfAlreadyConnected() {
        networkServiceHost.setConnectionState(ConnectionState.CONNECTED)
        networkServiceGuest.setConnectionState(ConnectionState.CONNECTED)

        assertFailsWith<IllegalStateException> {
            networkServiceHost.hostGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Host")
            networkServiceGuest.joinGame(NETWORK_SERVER, NETWORK_SECRET, "testID", "Guest")
        }
    }

    @Test
    fun disconnectResetsState() {
        initConnections()
        networkServiceGuest.disconnect()
        networkServiceHost.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkServiceHost.connectionState)
        assertEquals(ConnectionState.DISCONNECTED, networkServiceGuest.connectionState)
    }

    @Test
    fun startHostedGameAndStartJoinedGameWorksProperly() {
        initConnections()
        networkServiceHost.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.REMOTE, PlayerType.REMOTE),
            listOf(null, null),
            false
        )
        guestClient.playerTypes = mutableListOf(PlayerType.REMOTE, PlayerType.REMOTE)
        networkServiceGuest.setConnectionState(ConnectionState.WAITING_FOR_INIT)
        networkServiceGuest.startJoinedGame(initMessage)

        assertNotNull(rootServiceHost.currentGame)
        assertNotNull(rootServiceGuest.currentGame)
        assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD, networkServiceHost.connectionState)
        assertEquals(ConnectionState.PLAYING_WAITING_FOR_OPPONENT, networkServiceGuest.connectionState)
    }

    @Test
    fun startHostedGameFailsIfNotWaitingForGuests() {
        assertFailsWith<IllegalStateException> {
            networkServiceHost.startHostedGame(
                players = listOf("Host", "Guest"),
                playerTypes = listOf(PlayerType.REMOTE, PlayerType.REMOTE),
                botDifficulties = listOf(null, null),
                advancedHandCards = false
            )
        }
    }

    @Test
    fun sendAndReceiveSelectedStartingHandWorks() {
        initConnections()
        networkServiceHost.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.REMOTE, PlayerType.REMOTE),
            listOf(null, null),
            true
        )
        guestClient.playerTypes = mutableListOf(PlayerType.REMOTE, PlayerType.REMOTE)
        networkServiceGuest.setConnectionState(ConnectionState.WAITING_FOR_INIT)
        networkServiceGuest.startJoinedGame(initMessage)

        val game = checkNotNull(rootServiceHost.currentGame)
        val state = checkNotNull(game.currentState)

        val selectedCards = state.players[0].hand.take(3)
        networkServiceHost.sendSelectedStartingHand(selectedCards)
        val selectedStartingHandMessage = SelectedStartingHandMessage(selectedCards.map { it.id })
        networkServiceHost.receiveSelectedStartingHand(selectedStartingHandMessage, "Host")

        assertEquals(3, state.players[0].hand.size)
    }

    @Test
    fun sendSelectedStartingHandFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkServiceHost.sendSelectedStartingHand(emptyList())
        }
    }

    @Test
    fun sendAndReceiveSelectedRegionCardWorks() {
        initConnections()
        networkServiceHost.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.REMOTE, PlayerType.REMOTE),
            listOf(null, null),
            false
        )
        guestClient.playerTypes = mutableListOf(PlayerType.REMOTE, PlayerType.REMOTE)
        networkServiceGuest.setConnectionState(ConnectionState.WAITING_FOR_INIT)
        networkServiceGuest.startJoinedGame(initMessage)
        networkServiceHost.setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)

        val game = checkNotNull(rootServiceHost.currentGame)
        val state = checkNotNull(game.currentState)

        val selectedCard = state.players[0].hand[0]
        networkServiceHost.sendSelectedRegionCard(selectedCard)
        val selectedRegionCardMessage = SelectedRegionCardMessage(selectedCard.id)
        networkServiceHost.receiveSelectedRegionCard(selectedRegionCardMessage)

        assertEquals(2, state.players[0].hand.size)
    }

    @Test
    fun sendSelectedRegionCardFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkServiceHost.sendSelectedRegionCard(testRegionCard1)
        }
    }

    @Test
    fun sendAndReceiveOnPhaseTwoWorksProperly() {
        initConnections()
        networkServiceHost.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
        networkServiceHost.startHostedGame(
            listOf("Host", "Guest"),
            listOf(PlayerType.REMOTE, PlayerType.REMOTE),
            listOf(null, null),
            false
        )
        guestClient.playerTypes = mutableListOf(PlayerType.REMOTE, PlayerType.REMOTE)
        networkServiceGuest.setConnectionState(ConnectionState.WAITING_FOR_INIT)
        networkServiceGuest.startJoinedGame(initMessage)
        networkServiceHost.setConnectionState(ConnectionState.PLAYING_PHASE_TWO)

        val game = checkNotNull(rootServiceHost.currentGame)
        val state = checkNotNull(game.currentState)

        val selectedCard = state.availableRegionCards[0]
        networkServiceHost.sendOnPhaseTwo(null, selectedCard)
        val phaseTwoMessage = PhaseTwoMessage(null, selectedCard.id)
        networkServiceHost.receiveOnPhaseTwo(phaseTwoMessage)

        assertEquals(3, state.players[state.currentPlayer].hand.size)
    }

    @Test
    fun sendOnPhaseTwoFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkServiceHost.sendOnPhaseTwo(null, testRegionCard2)
        }
    }
}