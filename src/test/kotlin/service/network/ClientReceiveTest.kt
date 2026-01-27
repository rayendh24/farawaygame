package service

import entity.*
import service.network.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test 
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.IllegalStateException
import kotlin.collections.listOf

import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.common.notification.*
import tools.aqua.bgw.net.common.response.*
import entity.PlayerType
import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage


/**
 * Contains the tests for the following functions
 * - [NetworkClient.onInitReceived]
 * - [NetworkClient.onSelectedStartingHandReceived]
 * - [NetworkClient.onSelectedRegionCardReceived]
 * - [NetworkClient.onPhaseTwoReceived]
 */ 
class ClientReceiveTest { 

  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var networkService : NetworkService
  private lateinit var networkClient : NetworkClient
  private lateinit var initMessage : InitMessage
  private lateinit var phaseTwoMessage : PhaseTwoMessage
  private lateinit var selectedRegionCardMessage : SelectedRegionCardMessage
  private lateinit var selectStartingHandMessage : SelectedStartingHandMessage
  private lateinit var playerList : List<Pair<String,List<Int>>>
  private lateinit var drawStack  : List<Int>
  private lateinit var sanctuaryStack : List<Int>
  private lateinit var selectedCards : List<Int>
  private lateinit var game : FarawayGame
  private lateinit var state : GameState

  /**
   * Initialises the data we use in the tests
   */
  @BeforeEach
  fun setup() {
    rootService               = RootService()
    testRefreshable           = TestRefreshable(rootService)
    networkService            = NetworkService(rootService)
    networkClient             = NetworkClient("Client","server","secret",networkService)
    playerList                = listOf(Pair("Player1",listOf(0,1,2)), Pair("Player2",listOf(3,4,5)))
    drawStack                 = (6..67).toList()
    sanctuaryStack            = (68..112).toList()
    selectedCards             = (1..3).toList()
    initMessage               = InitMessage(playerList, drawStack,sanctuaryStack, false)
    selectStartingHandMessage = SelectedStartingHandMessage(selectedCards)

    networkService.addRefreshable(testRefreshable)
  }

/*
  @Test
  fun `onInitReceived calls Refreshable`() {
    networkClient.connect()
    networkClient.networkService.setConnectionState(ConnectionState.WAITING_FOR_INIT)
    assertFalse(testRefreshable.refreshAfterStartGameCalled)
    networkClient.onInitReceived(initMessage,"")
    assertTrue(testRefreshable.refreshAfterStartGameCalled)
  }
  
  @Test
  fun `onSelectedStartingHand calls Refreshable`() {
    rootService.gameService.startGame(
      players = listOf("Host","Guest"), listOf(null,null), 
      listOf(PlayerType.REMOTE,PlayerType.LOCAL), true
    )
    game  = checkNotNull(rootService.currentGame)
    state = checkNotNull(game.currentState)
    val player1 = state.players[0]

    assertFalse(testRefreshable.refreshAfterSelectRegionCardCalled)
    rootService.playerActionService.selectStartHand(player1.hand.take(3), player1)
    assertEquals(ConnectionState.PLAYING_SELECT_REGION_CARD,networkClient.networkService.connectionState)
    assertTrue(testRefreshable.refreshAfterSelectRegionCardCalled)
  }
   */ 

}
