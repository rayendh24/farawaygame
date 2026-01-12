package service

import kotlin.test.*
import org.junit.jupiter.api.assertThrows
import entity.*

/**
 * This class contains the test functions for [GameService.endTurn]
 */
class EndTurnTest {
    private lateinit var game: FarawayGame
    private lateinit var rootService: RootService
    private lateinit var testRefreshable: TestRefreshable
    private lateinit var state: GameState
    private lateinit var player1: Player
    private lateinit var player2: Player

    @BeforeTest
    fun setup() {
        game = FarawayGame()
        state = GameState(
            currentPlayer = 0,
            currentRound = 1,
            phase = Phase.PLAY_HAND_CARD
        )

        player1 = Player(
            name = "Player1",
            type = PlayerType.LOCAL,
        )

        player2 = Player(
            name = "Player2",
            type = PlayerType.LOCAL,
        )

        state.players.add(player1)
        state.players.add(player2)

        game.currentState = state

        rootService = RootService()
        testRefreshable = TestRefreshable(rootService)
        rootService.addRefreshable(testRefreshable)
        rootService.currentGame = game
    }


    /**
     * Tests turn switching with 2 Players, Player 0 ends turn.
     * Expectation: Current player becomes 1, Phase does not change, Refill is not called.
     */
    @Test
    fun testSwitchesToNextPlayer() {
        assertEquals(0, state.currentPlayer)

        assertEquals(
            state.phase, Phase.PLAY_HAND_CARD,
            "Current phase should be PLAY_HAND_CARD"
        )
        rootService.gameService.endTurn()

        assertEquals(1, state.currentPlayer, "Current player index should increment to 1")

        assertTrue(testRefreshable.refreshAfterEndTurnCalled, "Refreshable should be called")

        // TODO: check the test, after refillSelectableSanctuaryCards is implemented
        // Rule: it is not the last turn of PLAY_HAND_CARD, so selectableSanctuaryCards should not be refilled
//        assertEquals(
//            0,
//            state.players[state.currentPlayer % state.players.size].selectableSanctuaryCards.size,
//            "Should not refill sanctuary cards if it wasn't the last player in PLAY_HAND_CARD phase"
//        )

    }

    /**
     * Tests turn switching with 2 Players, Player 1 ends turn.
     * Expectation: Current player becomes 1, Phase does not change, Refill is not called.
     */
    @Test
    fun testSwitchesToNextPhase() {
        // Set to last player (Index 1 for 2 players)
        state.currentPlayer = 1

        rootService.gameService.endTurn()

        // Check Player Index (is set to 0 in endPhase())
        assertEquals(0, state.currentPlayer)

        assertTrue(testRefreshable.refreshAfterEndTurnCalled, "Refreshable should be called")

        // TODO: check the test, after refillSelectableSanctuaryCards is implemented
        //  it is the last turn of PLAY_HAND_CARD and should not be refilled
        // CORRECT THE real number of SanctuaryCards the first player next phase should see
//        assertEquals(
//            0,
//            state.players[state.currentPlayer % state.players.size].selectableSanctuaryCards.size,
//            "Should not refill sanctuary cards if it wasn't the last player in PLAY_HAND_CARD phase"
//        )


        // Phase should change to SELECT_CARDS
        assertEquals(
            Phase.SELECT_CARDS, state.phase,
            "Phase should change to selectableSanctuaryCards after last player ends turn"
        )
    }

}