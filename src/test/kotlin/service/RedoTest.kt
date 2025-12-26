package service
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.IllegalStateException
import entity.FarawayGame
import entity.GameState
import entity.Phase
import java.lang.IllegalArgumentException

/**
 * Contains the tests for redo function
 */
class RedoTest {
  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var game : FarawayGame

  /**
   * Sets up data needed in tests, it's run before
   * every test, hence the @BeforeEach tag
   */
  @BeforeEach
  fun setup() {
    rootService = RootService()
    testRefreshable = TestRefreshable(rootService)
    rootService.addRefreshable(testRefreshable)
    game = FarawayGame()
    rootService.currentGame = game
  }

  /**
   * Tests if redo() functions properly
   */
  @Test
  fun redoSuccessfully() {
    val gameState = GameState(
      currentPlayer = 0,
      currentRound  = 4,
      phase         = Phase.SELECT_REGION_CARD
    )
    val gameStateAtStack = GameState(
      currentPlayer  = 1,
      currentRound   = 3,
      phase          = Phase.SELECT_REGION_CARD
    )
    game.currentState = gameState
    game.redoStack.add(gameStateAtStack)
 
    rootService.playerActionService.redo()
    
    assertTrue(gameState in game.undoStack)
    assertEquals(gameStateAtStack, game.currentState)
    assertEquals(0,game.redoStack.size)
  }

  /**
   * Tests if redo() calls refreshAfterRedo()
   */
  @Test
  fun redoCallsRefreshable() {
    val gameState = GameState(
      currentPlayer = 0,
      currentRound  = 4,
      phase         = Phase.SELECT_REGION_CARD
    )
    val gameStateAtStack = GameState(
      currentPlayer  = 1,
      currentRound   = 3,
      phase          = Phase.SELECT_REGION_CARD
    )
    game.currentState = gameState
    game.redoStack.add(gameStateAtStack)
 
    assertFalse(testRefreshable.refreshAfterRedoCalled)
    rootService.playerActionService.redo()
    assertTrue(testRefreshable.refreshAfterRedoCalled)
  }

  /**
   * Tests if redo() throws IllegalArgumentException if
   * the redoStack is empty
   */
  @Test
  fun redoWithEmptyStacks() {
    val gameState = GameState(
      currentPlayer = 0,
      currentRound  = 4,
      phase         = Phase.SELECT_REGION_CARD
    )
    game.currentState = gameState
    assertThrows<IllegalArgumentException> {
      rootService.playerActionService.redo()
    }
  }

  /**
   * Tests if redo() throws IllegalStateException if 
   * currentGame is null
   */
  @Test
  fun redoWithNoGame() {
    rootService.currentGame = null
    assertThrows<IllegalStateException> {
      rootService.playerActionService.redo()
    }
  }
}
