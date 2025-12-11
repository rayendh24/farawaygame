package entity

import kotlin.test.BeforeTest
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

/**
 * This class contains the test data we use to check if we can successfully clone the [Player]
 * objects 
 */ 

class PlayerTest {

  private lateinit var player1 : Player
  private lateinit var player2 : Player
  private lateinit var testRegionCard : RegionCard
  private lateinit var testSanctuaryCard : SanctuaryCard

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
      questColors  = listOf(Color.RED, Color.BLUE),
      symbol       = listOf(),
      color        = Color.BLUE,
      questSymbol  = listOf(),
      regionTime   = 20,
      conditions   = listOf(Symbol.MINERAL)
    )
    testSanctuaryCard = SanctuaryCard(
      clue         = true,
      questPoints  = 5,
      night        = false,
      quest        = QuestType.CLUE,
      questColors  = listOf(),
      symbol       = listOf(Symbol.ANIMAL),
      color        = Color.COLORLESS,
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

    player2 = player1.clone()
  }

  /**
   * tests if all attributes of the [Player] object is cloned correctly
   */ 
  @Test
  fun testPlayerCloning() {
    assertTrue(player1.name.equals(player2.name))
    assertTrue(player1.type.equals(player2.type))
    assertTrue(player1.hand.equals(player2.hand))
    assertTrue(player1.playedRegionCards.equals(player2.playedRegionCards))
    assertTrue(player1.selectableSanctuaryCards.equals(player2.selectableSanctuaryCards))
    assertTrue(player1.playedSanctuaryCards.equals(player2.playedSanctuaryCards))
  }


}
