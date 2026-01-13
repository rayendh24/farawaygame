package service

import kotlin.test.*
import org.junit.jupiter.api.assertThrows
import entity.*

/**
 * This class contains the test functions for [GameService.endPhase]
 */
class EndPhaseTest {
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
     * Tests transition from PLAY_HAND_CARD to SELECT_CARDS.
     *
     * Expectations:
     * - Phase changes to SELECT_CARDS.
     * - Current player index resets to 0.
     * - Players are sorted by their playedRegionNr.
     */
    @Test
    fun testPlayHandCardToSelectCards() {
        state.phase = Phase.PLAY_HAND_CARD
        state.currentPlayer = 0 // Required precondition

        player1.playedRegionNr = 20
        player2.playedRegionNr = 5

        // Check initial order
        assertEquals(player1, state.players[0])

        rootService.gameService.endPhase()

        assertEquals(Phase.SELECT_CARDS, state.phase, "Phase should change to SELECT_CARDS")
        assertEquals(0, state.currentPlayer, "Current player should be reset to 0")

        // Check Sorting (Ascending order of playedRegionNr)
        assertEquals(player2, state.players[0],
            "Player 2 should be first (lower region nr)")
        assertEquals(player1, state.players[1], "Player 1 should be second")

        assertTrue(testRefreshable.refreshAfterEndPhaseCalled, "UI Refresh should be triggered")
    }

    /**
     * Tests transition from SELECT_CARDS to PLAY_HAND_CARD (New Round).
     *
     * Expectations:
     * - Phase changes to PLAY_HAND_CARD.
     * - Round number increments.
     * - Current player index resets to 0.
     * - Available region cards are refilled from the draw pile.
     */
    @Test
    fun testSelectCardsToPlayHandCard() {
        // Setup state
        state.phase = Phase.SELECT_CARDS
        state.currentRound = 1
        state.currentPlayer = 0 // Required precondition

        // Setup cards
        state.availableRegionCards.clear() // Should be cleared and refilled

        // Add cards to draw pile
        val card1 = RegionCard(
            clue = true,
            night = false,
            questPoints = 5,
            regionTime = 1
        )
        val card2 = RegionCard(
            clue = true,
            night = false,
            questPoints = 6,
            regionTime = 2
        )
        val card3 = RegionCard(
            clue = true,
            night = false,
            questPoints = 7,
            regionTime = 3
        )
        val card4 = RegionCard(
            clue = true,
            night = false,
            questPoints = 8,
            regionTime = 4
        )

        state.drawPileRegion.addAll(listOf(card1, card2, card3, card4))
        val initialDrawPileSize = state.drawPileRegion.size

        rootService.gameService.endPhase()

        assertEquals(Phase.PLAY_HAND_CARD, state.phase,
            "Phase should change to PLAY_HAND_CARD")
        assertEquals(2, state.currentRound, "Round should increment")
        assertEquals(0, state.currentPlayer, "Current player should be reset to 0")

        // Check Card Refill
        val expectedRefillSize = state.players.size + 1 // 2 players + 1 = 3
        assertEquals(expectedRefillSize, state.availableRegionCards.size,
            "Available region cards should be refilled")

        // Check Draw Pile reduced
        assertEquals(initialDrawPileSize - expectedRefillSize, state.drawPileRegion.size,
            "Draw pile should decrease")

        assertTrue(testRefreshable.refreshAfterEndPhaseCalled)
    }

    /**
     * Tests transition from SELECT_START_HAND (else branch) to PLAY_HAND_CARD.
     *
     * Expectations:
     * - Phase changes to PLAY_HAND_CARD.
     * - Current player index resets to 0.
     */
    @Test
    fun testStartToPlayHandCard() {
        state.phase = Phase.SELECT_STARTING_HAND
        state.currentPlayer = 0

        rootService.gameService.endPhase()

        assertEquals(Phase.PLAY_HAND_CARD, state.phase,
            "Phase should change to PLAY_HAND_CARD")
        assertEquals(0, state.currentPlayer, "Current player should be reset to 0")
        assertTrue(testRefreshable.refreshAfterEndPhaseCalled)
    }

    /**
     * TODO: activate, when endGame() is implemented
     * Tests the call of endGame(), when all players have 8 played regionCards.
     */
//    @Test
//    fun testCallOfEndGame() {
//        state.phase = Phase.SELECT_CARDS
//        state.currentPlayer = 0
//
//        val card1 = RegionCard(
//            clue = true,
//            night = false,
//            questPoints = 5,
//            regionTime = 1
//        )
//        repeat(8){
//            player1.playedRegionCards.add(card1)
//            player2.playedRegionCards.add(card1)
//        }
//        rootService.gameService.endPhase()
//        assertTrue(testRefreshable.refreshAfterEndGameCalled)
//    }

    /**
     * Tests that endPhase throws an exception if not all players have acted.
     */
    @Test
    fun testThrowsExceptionIfPreconditionFailed() {
        state.currentPlayer = 1

        assertThrows<IllegalArgumentException>("Should throw if currentPlayerIndex % size != 0") {
            rootService.gameService.endPhase()
        }
    }
}