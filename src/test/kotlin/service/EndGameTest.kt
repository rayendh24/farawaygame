package service

import kotlin.test.Test
import kotlin.test.BeforeTest
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals

import entity.*

/**
 * This class contains the tests for the [GameService.endGame] function
 */
class EndGameTest {
    private lateinit var player1: Player
    private lateinit var player2: Player
    private lateinit var gameState: GameState
    private lateinit var game: FarawayGame
    private lateinit var testRefreshable: TestRefreshable
    private lateinit var rootService: RootService
    private lateinit var testRegionCard1: RegionCard
    private lateinit var testRegionCard2: RegionCard
    private lateinit var testRegionCard3: RegionCard
    private lateinit var testRegionCard4: RegionCard
    private lateinit var testRegionCard5: RegionCard
    private lateinit var testRegionCard6: RegionCard
    private lateinit var testRegionCard7: RegionCard
    private lateinit var testRegionCard8: RegionCard
    private lateinit var testRegionCard9: RegionCard
    private lateinit var testRegionCard10: RegionCard
    private lateinit var testRegionCard11: RegionCard
    private lateinit var testSanctuaryCard1: SanctuaryCard
    private lateinit var testSanctuaryCard2: SanctuaryCard
    private lateinit var testSanctuaryCard3: SanctuaryCard

    /**
     * Sets up the data we need for the tests
     */
    @BeforeTest
    fun setup() {
        rootService = RootService()
        game = FarawayGame()
        gameState = GameState(currentPlayer = 0,currentRound = 10,
        phase = Phase.SELECT_CARDS)

        testRegionCard1 = RegionCard(
            clue = false, night = true,
            questPoints = 1, regionTime = 5,
            symbol = listOf(Symbol.ANIMAL, Symbol.PLANT),
            questSymbol = listOf(Symbol.ANIMAL),
            quest = QuestType.SYMBOL
        )
        testRegionCard2 = RegionCard(
            clue = true, night = true,
            questPoints = 2, regionTime = 20,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.GREEN,
            quest = QuestType.NIGHT,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard3 = RegionCard(
            clue = true, night = true,
            questPoints = 2, regionTime = 19,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.GREEN,
            quest = QuestType.NIGHT,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard4 = RegionCard(
            clue = true, night = false,
            questPoints = 0,regionTime = 19,
            biome = Biome.BLUE, quest = QuestType.NONE,
            symbol = listOf(Symbol.MINERAL),
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard5 = RegionCard(
            clue = true, night = false,
            questPoints = 0, regionTime = 19,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.YELLOW,
            quest = QuestType.NONE,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard6 = RegionCard(
            clue = true, night = false,
            questPoints = 0, regionTime = 19,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.RED,
            quest = QuestType.NONE,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard7 = RegionCard(
            clue = true, night = false,
            questPoints = 0, regionTime = 19,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.RED,
            quest = QuestType.NONE,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard8 = RegionCard(
            clue = true, night = false,
            questPoints = 10, regionTime = 19,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.RED,
            quest = QuestType.COLORSET,
            conditions = listOf(Symbol.MINERAL)
        )
        testRegionCard9 = RegionCard(
            clue = false, night = true,
            questPoints = 3, regionTime = 28,
            symbol = listOf(Symbol.MINERAL),
            biome = Biome.RED,
            quest = QuestType.SYMBOL,
            questSymbol = listOf(Symbol.MINERAL)
        )
        testRegionCard10 = RegionCard(
            clue = true, night = false,
            questPoints = 5, regionTime = 47,
            biome = Biome.BLUE,
            quest = QuestType.SYMBOL,
            questSymbol = listOf(Symbol.PLANT),
            conditions = listOf(Symbol.MINERAL, Symbol.MINERAL, Symbol.PLANT)
        )
        testRegionCard11 = RegionCard(
            clue = false, night = true,
            questPoints = 3, regionTime = 27,
            biome = Biome.GREEN,
            quest = QuestType.COLOR,
            questBiomes = listOf(Biome.GREEN, Biome.BLUE)
        )

        testSanctuaryCard1 = SanctuaryCard(
            clue = true, night = false,
            questPoints = 1,
            quest = QuestType.CLUE
        )
        testSanctuaryCard2 = SanctuaryCard(
            clue = false, night = false,
            questPoints = 0,
            symbol = listOf(Symbol.MINERAL)
        )
        testSanctuaryCard3 = SanctuaryCard(
            clue = false, night = true,
            questPoints = 2,
            biome = Biome.BLUE,
            quest = QuestType.NIGHT
        )

        player1 = Player(name = "Walter", type = PlayerType.LOCAL)
        player2 = Player(name = "Skyler", type = PlayerType.LOCAL)

        gameState.players.addAll(listOf(player1, player2))

        game.currentState = gameState
        rootService.currentGame = game
        testRefreshable = TestRefreshable(rootService)

        rootService.addRefreshable(testRefreshable)
        testRefreshable.reset()
    }

    /**
     * Tests if [GameService.endGame] calls the
     * [Refreshable.refreshAfterEndGame]
     */
    @Test
    fun endGameCallsRefreshable() {
        repeat(8) {
            player1.playedRegionCards.add(testRegionCard1)
            player2.playedRegionCards.add(testRegionCard2)
        }
        assertFalse(testRefreshable.refreshAfterEndGameCalled)
        rootService.gameService.endPhase()
        assertTrue(testRefreshable.refreshAfterEndGameCalled)
    }

    /**
     * Tests if [GameService.endGame] sets [RootService.currentGame]
     * to null at the end
     */
    @Test
    fun endGameResetsCurrentGame() {
        repeat(8) {
            player1.playedRegionCards.add(testRegionCard1)
            player2.playedRegionCards.add(testRegionCard2)
        }
        rootService.gameService.endPhase()
        assertEquals(null, rootService.currentGame)
    }

    /**
     * Tests if [GameService.calculatePoints] calculates
     * the points correctly with given hand
     */
    @Test
    fun endGameCalculatesPointsCorrectly() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val testPlayer1 = state.players[0]
        val testPlayer2 = state.players[1]
        repeat(8) {
            testPlayer1.playedRegionCards.add(testRegionCard1)
            testPlayer2.playedRegionCards.add(testRegionCard2)
        }
        rootService.gameService.endPhase()
        assertEquals(36, testPlayer1.score)
        assertEquals(72, testPlayer2.score)
        assertEquals(testPlayer2, testRefreshable.winner)

    }

    /**
     * Tests if [GameService.calculatePoints] calculates
     * [QuestType.COLORSET] properly
     */
    @Test
    fun endGameCalculatesPointsColorset() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val testPlayer1 = state.players[0]
        val testPlayer2 = state.players[1]

        testPlayer1.playedRegionCards.add(testRegionCard8)
        testPlayer1.playedRegionCards.add(testRegionCard2)
        testPlayer1.playedRegionCards.add(testRegionCard3)
        testPlayer1.playedRegionCards.add(testRegionCard4)
        testPlayer1.playedRegionCards.add(testRegionCard5)
        testPlayer1.playedRegionCards.add(testRegionCard6)
        testPlayer1.playedRegionCards.add(testRegionCard7)
        testPlayer1.playedRegionCards.add(testRegionCard8)

        repeat(8) {
            testPlayer2.playedRegionCards.add(testRegionCard2)
        }
        rootService.gameService.endPhase()
        assertEquals(16, testPlayer1.score)
    }


    /**
     * Tests if both players have equals points,
     * the winner is decided by who has the [RegionCard]
     * with the lowest [RegionCard.regionTime]
     */
    @Test
    fun endGameChoosesWinnerWithLowerRegionTime() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val testPlayer1 = state.players[0]
        val testPlayer2 = state.players[1]
        repeat(8) {
            testPlayer1.playedRegionCards.add(testRegionCard3)
            testPlayer2.playedRegionCards.add(testRegionCard2)
        }

        rootService.gameService.endPhase()
        assertEquals(72, testPlayer1.score)
        assertEquals(72, testPlayer2.score)
        // since player1 has lower regionTime, player1 should be the winner
        assertEquals(testPlayer1, testRefreshable.winner)
    }

    /**
     * Tests if [GameService.calculatePoints] calculates
     * [QuestType.SYMBOL] and [QuestType.CLUE] properly
     */
    @Test
    fun endGameCalculatesPointsSymbolAndClue() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val testPlayer1 = state.players[0]
        val testPlayer2 = state.players[1]

        repeat(4) {
            testPlayer1.playedRegionCards.add(testRegionCard10)
        }
        repeat(3) {
            testPlayer1.playedRegionCards.add(testRegionCard9)
        }
        testPlayer1.playedRegionCards.add(testRegionCard1)
        testPlayer1.playedSanctuaryCards.add(testSanctuaryCard1)
        testPlayer1.playedSanctuaryCards.add(testSanctuaryCard2)
        repeat(8) {
            testPlayer2.playedRegionCards.add(testRegionCard1)
        }

        rootService.gameService.endPhase()
        assertEquals(53, testPlayer1.score)
        assertEquals(36, testPlayer2.score)
        assertEquals(testPlayer1, testRefreshable.winner)
    }

    /**
     * Tests if [GameService.calculatePoints] calculates
     * [QuestType.COLOR] and [QuestType.NIGHT] properly
     */
    @Test
    fun endGameCalculatesPointsColorAndNight() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val testPlayer1 = state.players[0]
        val testPlayer2 = state.players[1]

        repeat(7) {
            testPlayer1.playedRegionCards.add(testRegionCard11)
        }
        testPlayer1.playedRegionCards.add(testRegionCard10)
        testPlayer1.playedSanctuaryCards.add(testSanctuaryCard3)
        repeat(8) {
            testPlayer2.playedRegionCards.add(testRegionCard1)
        }

        rootService.gameService.endPhase()
        assertEquals(142, testPlayer1.score)
        assertEquals(36, testPlayer2.score)
        assertEquals(testPlayer1, testRefreshable.winner)
    }
}
