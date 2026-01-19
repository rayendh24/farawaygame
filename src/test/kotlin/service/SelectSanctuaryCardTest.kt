package entity

import entity.*
import service.RootService
import service.TestRefreshable
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.IllegalArgumentException
import kotlin.checkNotNull
import kotlin.IllegalStateException
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Allows the player to play the selected sanctuary card.
 *
 * @param sanctuaryCard the [SanctuaryCard] selected by the player
 *
 * Preconditions:
 * - A game is running
 * - It is not the first round of the game
 * - The player has played a region card
 * - The region card on the left of the recently played card has a smaller number
 * - sanctuaryCard is in selectableSanctuaryCards
 *
 * Postconditions:
 * - The sanctuary card is added into exploration field
 *
 * @returns This method has no return value
 *
 * @throws IllegalStateException if no game is running
 * @throws IllegalArgumentException if the game is in the first round
 * @throws IllegalArgumentException if the player has not played a region card
 */
class SelectSanctuaryCardTest {
    private lateinit var testRefreshable: TestRefreshable
    private lateinit var testSanctuaryCard1: SanctuaryCard
    private lateinit var testSanctuaryCard2: SanctuaryCard
    private lateinit var game: FarawayGame
    private lateinit var state: GameState
    private lateinit var player1: Player
    private lateinit var rootService: RootService
    private lateinit var rootServiceWithOutGame: RootService
    private lateinit var testRegionCard1: RegionCard
    private lateinit var testRegionCard2: RegionCard

    /**
    * This function sets up the objects we use for the tests
    */
    @BeforeEach
    fun setup() {
        game = FarawayGame()
        state = GameState(
            currentPlayer = 0,
            currentRound = 2,
            phase = Phase.SELECT_CARDS
        )
        testSanctuaryCard1 = SanctuaryCard(
            clue = true,
            questPoints = 10,
            night = true,
            biome = Biome.GREEN,
            symbol = listOf(Symbol.PLANT, Symbol.ANIMAL)
        )
        testSanctuaryCard2 = SanctuaryCard(
            clue = false,
            questPoints = 9,
            night = false,
            biome = Biome.RED
        )
        testRegionCard1 = RegionCard(
            clue = true,
            night = false,
            questPoints = 10,
            regionTime = 1
        )
        testRegionCard2 = RegionCard(
            clue = false,
            night = true,
            questPoints = 0,
            regionTime = 4
        )
        player1 = Player(
            name = "Player1",
            type = PlayerType.LOCAL,
        )
        state.players.add(player1)
        game.currentState = state
        player1.selectableSanctuaryCards.add(testSanctuaryCard1)

        rootService = RootService()
        testRefreshable = TestRefreshable(rootService)
        rootService.addRefreshable(testRefreshable)
        rootServiceWithOutGame = RootService()
        rootService.currentGame = game
    }

    /**
    * Test if the function throws IllegalArgumentException
    * if the function is called in the first round
    */
    @Test
    fun selectSanctuaryCardInFirstRound() {
        val state = checkNotNull(game.currentState)
        state.currentRound = 1
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.selectSanctuaryCard(testSanctuaryCard1)
        }
    }

    /**
    * Test if the function throws IllegalStateException 
    * if the function is called with RootService.currentGame == null
    */
    @Test
    fun selectSanctuaryCardWithoutGame() {
        assertThrows<IllegalStateException> {
            rootServiceWithOutGame.playerActionService.selectSanctuaryCard(testSanctuaryCard2)
        }
    }

    /**
    * Test if function throws IllegalArgumentException
    * if a [SanctuaryCard] outside of Player's hand is given
    * as a parameter 
    */
    @Test
    fun selectSanctuaryCardNotSelectable() {
        assertThrows<IllegalArgumentException> {
            rootService.playerActionService.selectSanctuaryCard(testSanctuaryCard2)
        }
    }

    /**
    * Tests if the function works properly
    */
    @Test
    fun selectSanctuaryCardSuccessful() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val player1 = state.players[0]
        player1.playedRegionCards.add(testRegionCard1)
        player1.playedRegionCards.add(testRegionCard2)

        rootService.playerActionService.selectSanctuaryCard(testSanctuaryCard1)

        assertTrue(testSanctuaryCard1 in player1.playedSanctuaryCards)
        assertEquals(0, player1.selectableSanctuaryCards.size)
    }

    /**
     * Tests if the remaining [SanctuaryCard]s are sent back to 
     * [GameState.drawPileSanctuary] if player's hand is not empty
     */
    @Test
    fun selectSanctuaryCardSendsSancturiesToPile() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val player1 = state.players[0]

        player1.playedRegionCards.add(testRegionCard1)
        player1.playedRegionCards.add(testRegionCard2)
        player1.selectableSanctuaryCards.add(testSanctuaryCard2)

        rootService.playerActionService.selectSanctuaryCard(testSanctuaryCard1)

        assertTrue(testSanctuaryCard1 in player1.playedSanctuaryCards)
        assertEquals(1, state.drawPileSanctuary.size, "Sanctuary Card should've been sent to the draw pile")
        assertEquals(testSanctuaryCard2, state.drawPileSanctuary[0])
        assertEquals(0, player1.selectableSanctuaryCards.size)
    }

    /**
    * Tests if the function calls [Refreshable.refreshAftersSelectSanctuaryCard]
    */
    @Test
    fun selectSanctuaryCardCallsRefreshables() {
        assertFalse(testRefreshable.refreshAfterSelectSanctuaryCardCalled)

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val player1 = state.players[0]
        player1.playedRegionCards.add(testRegionCard1)
        player1.playedRegionCards.add(testRegionCard2)
        rootService.playerActionService.selectSanctuaryCard(testSanctuaryCard1)
        assertTrue(testRefreshable.refreshAfterSelectSanctuaryCardCalled)
    }


} 
