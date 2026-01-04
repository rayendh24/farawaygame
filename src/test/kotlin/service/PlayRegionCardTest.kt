package service

import entity.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.IllegalArgumentException
import kotlin.IllegalStateException
import org.junit.jupiter.api.assertThrows
import service.TestRefreshable

/**
 * This class contains the test functions for playRegionCard
*/
class PlayRegionCard {
  private lateinit var game : FarawayGame
  private lateinit var state : GameState
  private lateinit var testRegionCard1 : RegionCard
  private lateinit var testRegionCard2 : RegionCard
  private lateinit var player1 : Player 
  private lateinit var player2 : Player 
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var rootService : RootService
  private lateinit var rootServiceNoGame : RootService

  /**
   * This function sets up the data used for tests. 
   * This function runs before each test, hence @BeforeEach
   */
  @BeforeEach
  fun setup() {
    rootService = RootService()
    rootServiceNoGame = RootService()
    game        = FarawayGame()
    testRefreshable = TestRefreshable(rootService)
    rootService.addRefreshable(testRefreshable)

    state = GameState(
      currentPlayer     = 0,
      currentRound      = 2,
      phase             = Phase.PLAY_HAND_CARD 
    )

    player1 = Player(
      name = "Max Mustermann",
      type = PlayerType.LOCAL
    )

    state.players.add(player1)

    testRegionCard1 = RegionCard(
      clue = false,
      questPoints = 10,
      regionTime = 10,
      night = true
    )

    testRegionCard2 = RegionCard(
      clue = true,
      questPoints = 25,
      night = false,
      regionTime = 5
    )
    
    player1.hand.add(testRegionCard1)

    game.currentState = state
    rootService.currentGame = game
  }

  /**
   * This function resets refreshableStates. 
   * This function runs after each test, hence @AfterEach
   */
  @AfterEach
  fun reset() {
    testRefreshable.reset()
  }

  /**
   * Tests if playRegionCard functions properly
   */
  @Test
  fun playRegionCardSuccessful() {
    val testGame = checkNotNull(rootService.currentGame)
    rootService.playerActionService.playRegionCard(testRegionCard1)
    assertEquals(0, player1.hand.size)
    assertEquals(testRegionCard1, player1.playedRegionCards[0])
    assertTrue(testGame.undoStack.isNotEmpty())

  }

  /**
   * Tests if playRegionCard calls the refreshable
   */
  @Test
  fun playRegionCardCallsRefreshable() {
    assertFalse(testRefreshable.refreshAfterPlayCardCalled)
    rootService.playerActionService.playRegionCard(testRegionCard1)
    assertTrue(testRefreshable.refreshAfterPlayCardCalled)
  }

  /**
   * Tests if playRegionCard throws IllegalStateException
   * if [RootService.currentGame] is null
   */
  @Test
  fun playRegionCardThrowsWithNoGame() {
    assertThrows<IllegalStateException> {
      rootServiceNoGame.playerActionService.playRegionCard(testRegionCard1)
    }
  }

  /**
   * Tests if playRegionCard throws IllegalArgumentException
   * if played [RegionCard] is not in [Player]'s hand
   */
  @Test
  fun playRegionCard_RegionCardNotInHand() {
    assertThrows<IllegalArgumentException> {
      rootService.playerActionService.playRegionCard(testRegionCard2)
    }
  }

  /**
   * Tests if playRegionCard throws IllegalArgumentException
   * if [GameState.phase] is not PLAY_HAND_CARD
   */
  @Test
  fun playRegionCard_NotInRightPhase() {
    val testGame = checkNotNull(rootService.currentGame)
    val testState = checkNotNull(testGame.currentState)
    testState.phase = Phase.SELECT_SANCTUARY_CARD

    assertThrows<IllegalArgumentException> {
      rootService.playerActionService.playRegionCard(testRegionCard2)
    }
  }


}
