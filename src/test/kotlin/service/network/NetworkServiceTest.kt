package service.network

import service.RootService
import kotlin.test.*
import entity.*

class NetworkServiceTest {
    private lateinit var rootService: RootService
    private lateinit var networkService: NetworkService
    private lateinit var networkClient: NetworkClient
    private lateinit var testRegionCard: RegionCard

    @BeforeTest
    fun setup() {
        rootService = RootService()
        networkService = NetworkService(rootService)
        networkClient = NetworkClient("name", "server", "secret", networkService)
        networkService.setConnectionState(ConnectionState.DISCONNECTED)

        testRegionCard = RegionCard(
            clue = true, night = true,
            questPoints = 1, regionTime = 1
        )
    }

    @Test
    fun hostGameFailsIfAlreadyConnected() {
        networkService.setConnectionState(ConnectionState.CONNECTED)

        assertFailsWith<IllegalStateException> {
            networkService.hostGame(
                "server",
                "secret",
                "session",
                "host"
            )
        }
    }

    @Test
    fun joinGameFailsIfAlreadyConnected() {
        networkService.setConnectionState(ConnectionState.CONNECTED)

        assertFailsWith<IllegalStateException> {
            networkService.joinGame(
                "server",
                "secret",
                "session",
                "guest"
            )
        }
    }

    @Test
    fun disconnectResetsStateEvenIfNoClient() {
        networkService.disconnect()

        assertEquals(ConnectionState.DISCONNECTED, networkService.connectionState)
    }

    @Test
    fun startHostedGameFailsIfNotWaitingForGuests() {
        assertFailsWith<IllegalStateException> {
            networkService.startHostedGame(
                players = listOf("Aqua", "Bola"),
                playerTypes = listOf(PlayerType.REMOTE, PlayerType.REMOTE),
                botDifficulties = listOf(null, null),
                advancedHandCards = false
            )
        }
    }

    @Test
    fun sendSelectedStartingHandFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkService.sendSelectedStartingHand(emptyList())
        }
    }

    @Test
    fun sendSelectedRegionCardFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkService.sendSelectedRegionCard(testRegionCard)
        }
    }

    @Test
    fun sendOnPhaseTwoFailsInWrongState() {
        assertFailsWith<IllegalArgumentException> {
            networkService.sendOnPhaseTwo(null, testRegionCard)
        }
    }
}