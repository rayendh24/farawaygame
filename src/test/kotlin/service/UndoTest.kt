package service
import entity.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows
import java.lang.IllegalArgumentException
import kotlin.test.*

/**
 * Tests the Undo() function
 */
class UndoTest {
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

    /***
     * Test if Undo works properly
     */
    @Test
    fun undoWorks(){
        val currentState = GameState(currentPlayer = 2, currentRound = 1, phase = Phase.SELECT_CARDS)
        val loadedState = GameState(currentPlayer = 1, currentRound = 1, phase = Phase.SELECT_CARDS)

        game.currentState = currentState
        game.undoStack.add(loadedState)

        rootService.playerActionService.undo()

        assertTrue(currentState in game.redoStack)
        assertEquals(loadedState, game.currentState)
        assertEquals(0,game.undoStack.size)
        assertTrue(testRefreshable.refreshAfterUndoCalled)
    }

    /**
     * Tests if undo works when Stack is empty
     */
    @Test
    fun undoEmptyStack(){
        val currentState = GameState(currentPlayer = 2, currentRound = 1, phase = Phase.SELECT_CARDS)

        game.currentState = currentState

        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.undo()
        }
    }

    /**
     * Tests if undo works when no Game is active
     */
    @Test
    fun undoNoGame() {
        rootService.currentGame = null
        assertThrows<IllegalStateException> {
            rootService.playerActionService.undo()
        }
    }
}