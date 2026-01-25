package service

import entity.*
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.IllegalArgumentException
import kotlin.IllegalStateException
import org.junit.jupiter.api.assertThrows


/**
 * This class contains the tests for [PlayerActionService.selectRegionCard] function
 */
class SelectRegionCardTest {
    private lateinit var testRefreshable: TestRefreshable
    private lateinit var testRegionCard1: RegionCard
    private lateinit var testRegionCard2: RegionCard
    private lateinit var game: FarawayGame
    private lateinit var state: GameState
    private lateinit var player1: Player
    private lateinit var player2: Player
    private lateinit var rootService: RootService
    private lateinit var rootServiceWithOutGame: RootService

    /**
     * This function sets up the necessary objects to use in tests. This function runs before
     * every single test, hence the @BeforeTest tag
     */
    @BeforeTest
    fun setup() {
        state = GameState(
            currentPlayer = 0,
            currentRound = 1,
            phase = Phase.SELECT_CARDS
        )
        game = FarawayGame()
        testRegionCard1 = RegionCard(
            id = 3,
            clue = false,
            questPoints = 6,
            night = false,
            regionTime = 10,
            biome = Biome.RED
        )
        testRegionCard2 = RegionCard(
            id = 5,
            clue = false,
            questPoints = 6,
            night = false,
            regionTime = 10,
            biome = Biome.BLUE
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
        state.availableRegionCards.add(testRegionCard1)
        game.currentState = state

        rootService = RootService()
        testRefreshable = TestRefreshable(rootService)
        rootService.addRefreshable(testRefreshable)
        rootServiceWithOutGame = RootService()
        rootService.currentGame = game

        testRefreshable.reset()
    }

    /**
     *  Test to check that [PlayerActionService.selectRegionCard] functions as expected when called.
     */
    @Test
    fun testSelectRegionCardWorksProperly() {
        assertFalse(testRefreshable.refreshAfterSelectRegionCardCalled)
        val currentState = checkNotNull(game.currentState)
        rootService.playerActionService.selectRegionCard(testRegionCard1)

        // Refreshable should be called
        assertTrue(testRefreshable.refreshAfterSelectRegionCardCalled)

        // RegionCard should be in player's hand
        assertTrue(testRegionCard1 in player1.hand)
        // Game field should be empty since it initialised with one region card
        assertEquals(0, currentState.availableRegionCards.size)

        testRefreshable.reset()
    }

    /**
     * Test to check that [PlayerActionService.selectRegionCard] throws error when selecting a region
     * card is not found in the game field
     */
    @Test
    fun testSelectRegionCardNotInGameField() {
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.selectRegionCard(testRegionCard2)
        }
        // Since this throws an error, it shouldn't call the refreshable
        //assertFalse(testRefreshable.refreshAfterSelectRegionCardCalled)

        testRefreshable.reset()
    }

    /**
     * Test to check that selectRegionCard throws [IllegalStateException] if
     * currentGame equals null
     */
    @Test
    fun testSelectRegionCard_ThrowsIllegalStateException() {
        assertThrows<IllegalStateException> {
            rootServiceWithOutGame.playerActionService.selectRegionCard(testRegionCard1)
        }
        // Since this throws an error, it shouldn't call the refreshable
        assertFalse(testRefreshable.refreshAfterSelectRegionCardCalled)

        testRefreshable.reset()
    }

    /**
     * Test to make sure function is not executed if game is in last round
     */
    @Test
    fun testSelectRegionCardLastRound() {
        game.currentState = GameState(
            currentPlayer = 0,
            currentRound = 8,
            players = mutableListOf(player1, player2),
            phase = Phase.SELECT_CARDS
        )
        val currentState = checkNotNull(game.currentState)
        currentState.availableRegionCards.add(testRegionCard1)
        rootService.playerActionService.selectRegionCard(testRegionCard1)
        assertTrue(testRegionCard1 in currentState.availableRegionCards)
        assertFalse(testRegionCard1 in player1.hand)
    }
}
