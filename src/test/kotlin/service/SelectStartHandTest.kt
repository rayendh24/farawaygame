package service

import entity.*
import kotlin.test.*

/**
 * This class contains the tests for [PlayerActionService.selectStartHand] function
 */
class SelectStartHandTest {
    private lateinit var game: FarawayGame
    private lateinit var gameState: GameState
    private lateinit var player1: Player
    private lateinit var regionCard1: RegionCard
    private lateinit var regionCard2: RegionCard
    private lateinit var regionCard3: RegionCard
    private lateinit var regionCard4: RegionCard
    private lateinit var regionCard5: RegionCard
    private lateinit var rootService: RootService

    /**
     * Initialize service to set up the test environment. This function is executed before every test.
     */
    @BeforeTest
    fun setup() {
        game = FarawayGame()
        gameState = GameState(
            currentPlayer = 0,
            currentRound = 0,
            phase = Phase.SELECT_STARTING_HAND
        )
        player1 = Player(
            name = "Bob",
            type = PlayerType.LOCAL
        )
        regionCard1 = RegionCard(
            clue = true,
            questPoints = 7,
            night = false,
            regionTime = 10,
            biome = Biome.GREEN
        )
        regionCard2 = RegionCard(
            clue = true,
            questPoints = 3,
            night = true,
            regionTime = 28,
            biome = Biome.GREEN
        )
        regionCard3 = RegionCard(
            clue = true,
            questPoints = 3,
            night = false,
            regionTime = 1,
            biome = Biome.BLUE
        )
        regionCard4 = RegionCard(
            clue = false,
            questPoints = 8,
            night = true,
            regionTime = 19,
            biome = Biome.RED
        )
        regionCard5 = RegionCard(
            clue = false,
            questPoints = 4,
            night = true,
            regionTime = 44,
            biome = Biome.YELLOW
        )
        player1.hand.addAll(listOf<RegionCard>(regionCard1, regionCard2, regionCard3, regionCard4, regionCard5))
        game.currentState = gameState
        gameState.players.add(player1)
        rootService = RootService()
        rootService.currentGame = game
    }

    /**
     * Test selecting hand cards successfully
     */
    @Test
    fun testSelectHandSuccess() {
        rootService.playerActionService.selectStartHand(listOf(regionCard1, regionCard2, regionCard3), player1)
        val unselectedCards = listOf<RegionCard>(regionCard4, regionCard5)
        assertEquals(3, player1.hand.size)
        assertTrue(gameState.drawPileRegion.containsAll(unselectedCards))
    }

    /**
     * Test selecting more than three hand cards
     */
    @Test
    fun testSelectMoreThanThree() {
        assertFailsWith<IllegalArgumentException> {
            rootService.playerActionService.selectStartHand(
                listOf(regionCard1, regionCard2, regionCard3, regionCard4),
                player1
            )
        }
        assertEquals(5, player1.hand.size)
        assertFalse(gameState.drawPileRegion.contains(regionCard5))
    }

    /**
     * Test selecting card not in hand
     */
    @Test
    fun testSelectCardNotInHand() {
        val regionCard6 = RegionCard(
            clue = false,
            questPoints = 8,
            night = true,
            regionTime = 19,
            biome = Biome.YELLOW
        )
        assertFailsWith<IllegalArgumentException> {
            rootService.playerActionService.selectStartHand(
                listOf(regionCard1, regionCard2, regionCard6),
                player1
            )
        }
        val unselectedCards = listOf<RegionCard>(regionCard4, regionCard5)
        assertEquals(5, player1.hand.size)
        assertFalse(gameState.drawPileRegion.containsAll(unselectedCards))
    }
}
