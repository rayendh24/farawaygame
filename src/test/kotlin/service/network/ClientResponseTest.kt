package service

import service.network.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test 
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.IllegalStateException

import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.common.notification.*
import tools.aqua.bgw.net.common.response.*
import entity.PlayerType

class ClientResponseTest {
  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var networkService : NetworkService
  private lateinit var networkClient : NetworkClient
  private lateinit var gameResponseSuccess : CreateGameResponse
  private lateinit var joinResponseSuccess : JoinGameResponse
  private lateinit var gameResponseFailure : CreateGameResponse
  private lateinit var joinResponseFailure : JoinGameResponse
  private lateinit var playerJoinedNotification : PlayerJoinedNotification
  private lateinit var playerLeftNotification : PlayerLeftNotification
  private lateinit var gameActionResponse : GameActionResponse
  private lateinit var errorMessages : Errors


  @BeforeEach
  fun setup() {
    rootService               = RootService()
    testRefreshable           = TestRefreshable(rootService)
    networkService            = NetworkService(rootService)
    networkClient             = NetworkClient("Client","server","secret",networkService)
    gameResponseSuccess       = CreateGameResponse(Pair(CreateGameResponseStatus.SUCCESS,"Session ID"))
    gameResponseFailure       = CreateGameResponse(Pair(CreateGameResponseStatus.SERVER_ERROR, "Session ID"))
    joinResponseSuccess       = JoinGameResponse(JoinGameResponseStatus.SUCCESS, "Session ID", networkClient.joinedPlayers, "Message" )
    joinResponseFailure       = JoinGameResponse(JoinGameResponseStatus.SERVER_ERROR, "Session ID", networkClient.joinedPlayers, "Message")
    playerJoinedNotification  = PlayerJoinedNotification("Player joined", "Sender")
    playerLeftNotification    = PlayerLeftNotification("Player left", "Sender")
    errorMessages             = Errors(mutableMapOf())
    gameActionResponse        = GameActionResponse(GameActionResponseStatus.SERVER_ERROR, errorMessages)

    networkService.addRefreshable(testRefreshable)
  }

  @Test
  fun `onCreateGameResponse throws Exception without valid connection status`() {
    networkService.setConnectionState(ConnectionState.DISCONNECTED)
    assertThrows<IllegalStateException> {
      networkClient.onCreateGameResponse(gameResponseSuccess)
    }
  }

  @Test
  fun `onCreateGameResponse works properly`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    networkClient.onCreateGameResponse(gameResponseSuccess)

    assertEquals(1,networkClient.joinedPlayers.size)
    assertEquals(PlayerType.LOCAL,networkClient.playerTypes.last(), "Last added playerType should've been LOCAL")
    assertEquals(ConnectionState.WAITING_FOR_GUESTS,networkService.connectionState)
    assertEquals("Session ID",networkClient.sessionId)
  }

  @Test
  fun `onCreateGameResponse throws IllegalStateException with status if response is not SUCCESS`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)

    assertThrows<IllegalStateException> {
      networkClient.onCreateGameResponse(gameResponseFailure)
    }
  }

  @Test
  fun `onJoinGameResponse throws IllegalStateException without valid connection state`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    assertThrows<IllegalStateException> {
      networkClient.onJoinGameResponse(joinResponseSuccess)
    }
  }

  @Test
  fun `onJoinGameResponse works properly`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    networkClient.onJoinGameResponse(joinResponseSuccess)

    assertEquals(PlayerType.LOCAL,networkClient.playerTypes.last())
    assertTrue(networkClient.joinedPlayers.containsAll(joinResponseSuccess.opponents))
    assertEquals(1,networkClient.joinedPlayers.size)
    assertEquals("Session ID",networkClient.sessionId)
    assertEquals(joinResponseSuccess.opponents[0], networkClient.playerName)
    assertEquals(ConnectionState.WAITING_FOR_INIT, networkService.connectionState)
  }

  @Test
  fun `onJoinGameResponse throws IllegalStateException with status if response is not SUCCESS`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    assertThrows<IllegalStateException> {
      networkClient.onJoinGameResponse(joinResponseFailure)
    }
  }

  @Test
  fun `onPlayerJoined throws IllegalStateException without a valid ConnectionState`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    assertThrows<IllegalStateException> {
      networkClient.onPlayerJoined(playerJoinedNotification)
    }
  }

  @Test
  fun `onPlayerJoined works properly`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
    assertFalse(testRefreshable.refreshAfterPlayerAdjustmentCalled)

    networkClient.onPlayerJoined(playerJoinedNotification)

    assertEquals(playerJoinedNotification.sender, networkClient.joinedPlayers.last())
    assertTrue(testRefreshable.refreshAfterPlayerAdjustmentCalled)

    testRefreshable.reset()
  }

  @Test
  fun `onPlayerLeftWorksProperly`() {
    networkClient.connect()

    assertFalse(testRefreshable.refreshAfterPlayerAdjustmentCalled)
    networkClient.onPlayerLeft(playerLeftNotification)
    assertTrue(testRefreshable.refreshAfterPlayerAdjustmentCalled)

    assertFalse(playerLeftNotification.sender in networkClient.joinedPlayers)
    assertEquals(ConnectionState.DISCONNECTED, networkClient.networkService.connectionState)
    assertEquals(null, networkService.currentClient)

    testRefreshable.reset()
  }

  @Test
  fun `onGameActionResponse throws IllegalStateException without a valid connection state`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_INIT)
    assertThrows<IllegalStateException> {
      networkClient.onGameActionResponse(gameActionResponse)
    }
  }

  @Test
  fun `onGameActionResponse call disconnectAndError() if status is not SUCCESS`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
    assertThrows<IllegalStateException> {
      networkClient.onGameActionResponse(gameActionResponse)
    }
  }

}
