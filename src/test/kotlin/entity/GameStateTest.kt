package entity

import kotlin.test.BeforeTest
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

/**
 * This class contains the test data we use to check if we can successfully clone the [GameState]
 * objects 
 */ 
class GameStateTest {
    private lateinit var player1 : Player
    private lateinit var bot : Player
    private lateinit var gameState : GameState
    private lateinit var clonedState: GameState
    private lateinit var testSanctuaryCard : SanctuaryCard
    private lateinit var testRegionCard : RegionCard

    /**
     * This function is used to set up test data,
     * it runs before all tests, hence the @BeforeTest tag
     */ 
    @BeforeTest
    fun setup() {

    testRegionCard = RegionCard(
      clue         = false,
      questPoints  = 10,
      night        = true,
      quest        = QuestType.COLOR,
      questBiomes  = listOf(Biome.RED, Biome.BLUE),
      symbol       = listOf(),
      biome        = Biome.BLUE,
      questSymbol  = listOf(),
      regionTime   = 20,
      conditions   = listOf(Symbol.MINERAL)
    )
    testSanctuaryCard = SanctuaryCard(
      clue         = true,
      questPoints  = 5,
      night        = false,
      quest        = QuestType.CLUE,
      questBiomes  = listOf(),
      symbol       = listOf(Symbol.ANIMAL),
      biome        = Biome.NONE,
      questSymbol  = listOf(Symbol.MINERAL)
    )
    player1 = Player(
      name = "Player1",
      type = PlayerType.LOCAL
    )
    player1.hand.add(testRegionCard)
    player1.playedRegionCards.add(testRegionCard)
    player1.selectableSanctuaryCards.add(testSanctuaryCard)
    player1.playedSanctuaryCards.add(testSanctuaryCard)

    bot = Player(
        name            = "Bot",
        type            = PlayerType.BOT,
        botDifficulty   = 2,
    )
    gameState = GameState(
        currentPlayer    = 0,
        phase            = Phase.SELECT_CARDS,
        currentRound     = 0
    )
    gameState.players.add(player1)
    gameState.players.add(bot)
    gameState.drawPileSanctuary.add(testSanctuaryCard)
    gameState.drawPileRegion.add(testRegionCard)
    gameState.availableRegionCards.add(testRegionCard)

    clonedState = gameState.clone()
    }

    /**
     * tests if all attributes of the [GameState] object is cloned correctly
     */ 
    @Test
    fun testGameStateCloning() {
        assertTrue(gameState.players[0].name.equals(clonedState.players[0].name))
        assertTrue(gameState.phase.equals(clonedState.phase))
        assertTrue(gameState.currentRound.equals(clonedState.currentRound))
        assertTrue(gameState.drawPileSanctuary.equals(clonedState.drawPileSanctuary))
        assertTrue(gameState.drawPileRegion.equals(clonedState.drawPileRegion))
    }

}
