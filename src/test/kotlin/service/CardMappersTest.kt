package service

import entity.*
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import java.io.File

/**
 * Contains the tests for the helper functions in [CardMappers]
 */
class CardMappersTest {

  /**
   * Tests if our DTO2Entity functions parses and 
   * converts data accurately
   */
    @Test
    fun `testCard0 - RegionCard without quest`() {
      val card = cards[0].toEntity()
      assertTrue(card is RegionCard)
      val regionCard = card as RegionCard
      assertEquals(Biome.RED, regionCard.biome)
      assertEquals(false,regionCard.night)
      assertEquals(1, regionCard.regionTime)
      assertEquals(listOf(Symbol.MINERAL,Symbol.ANIMAL), regionCard.symbol)
      assertFalse(regionCard.clue)
      assertEquals(QuestType.NONE, regionCard.quest)
    }

    /**
     * Test if our DTO-funtions converts a [RegionCard]
     * with questPoints accurately
     */
    @Test
    fun `testCard2 - RegionCard with questPoints`() {
      val card = cards[2].toEntity()
      assertTrue(card is RegionCard)
      val regionCard = card as RegionCard
      assertEquals(Biome.GREEN, regionCard.biome)
      assertEquals(listOf<Symbol>(), regionCard.symbol)
      assertEquals(4, regionCard.questPoints)
      assertEquals(listOf<Symbol>(), regionCard.conditions)
    }

    /**
     * Test if our DTO-funtions converts a [RegionCard]
     * with a questType accurately
     */
    @Test
    fun `testCard10 - RegionCard with QuestType`() {
      val card = cards[10].toEntity()
      assertTrue(card is RegionCard)
      val regionCard = card as RegionCard
      assertEquals(11, regionCard.regionTime)
      assertEquals(2, regionCard.questPoints)
      assertEquals(QuestType.CLUE, regionCard.quest)
    }

    /**
     * Tests if our DTO-functions convert a [SanctuaryCard]
     * with a quest accurately
     */
    @Test
    fun `testCard68 - SanctuaryCard with quest`() {
      val card = cards[68].toEntity()
      assertTrue(card is SanctuaryCard)
      val sanctuaryCard = card as SanctuaryCard
      assertEquals(Biome.GREEN, sanctuaryCard.biome)
      assertEquals(listOf<Symbol>(), sanctuaryCard.symbol)
      assertEquals(QuestType.COLOR, sanctuaryCard.quest)
      assertEquals(listOf<Biome>(Biome.GREEN), sanctuaryCard.questBiomes)
    } 

    /**
     * Tests if we converted a [RegionCard] with a 
     * quest = [QuestType.COLORSET]
     */
    @Test
    fun `test card 17 - biome_all quest (COLORSET type)`() {
      val card = cards[17].toEntity()

      val regionCard = card as RegionCard
      assertEquals(Biome.GREEN, regionCard.biome)
      assertEquals(QuestType.COLORSET, regionCard.quest)
      assertEquals(10, regionCard.questPoints)
      assertTrue(regionCard.questBiomes.isEmpty())
    }

    /**
     * Tests if we converted a [SanctuaryCard] with a 
     * quest = [QuestType.COLORSET]
     */
    @Test
    fun `test card 89 - sanctuary with biome_all quest`() {
      val card = cards[89].toEntity()

      assertTrue(card is SanctuaryCard)
      val sanctuaryCard = card as SanctuaryCard
      assertEquals(Biome.YELLOW, sanctuaryCard.biome)
      assertEquals(QuestType.COLORSET, sanctuaryCard.quest)
      assertEquals(4, sanctuaryCard.questPoints)
      assertTrue(sanctuaryCard.questBiomes.isEmpty())
    }

    /**
     * Tests if we converted a card with multiple [Symbol]s as conditions
     */
    @Test
    fun `test card 39 - complex quest with multiple prerequisites`() {
      val card = cards[39].toEntity()

      val regionCard = card as RegionCard
      assertEquals(Biome.BLUE, regionCard.biome)
      assertTrue(regionCard.night)
      assertEquals(QuestType.NIGHT, regionCard.quest)
      assertEquals(3, regionCard.questPoints)
      // Quest requires 1 mineral, 1 animal, 1 plant
      assertEquals(3, regionCard.questSymbol.size)
      assertTrue(regionCard.questSymbol.contains(Symbol.MINERAL))
      assertTrue(regionCard.questSymbol.contains(Symbol.ANIMAL))
      assertTrue(regionCard.questSymbol.contains(Symbol.PLANT))
    }

    /**
     * Test to see if a quest with high [RegionCard.questPoints] 
     * is converted correctly
     */
    @Test
    fun `test card 67 - high value quest`() {
      val card = cards[67].toEntity()

      val regionCard = card as RegionCard
      assertEquals(Biome.BLUE, regionCard.biome)
      assertEquals(24, regionCard.questPoints)
      assertEquals(5, regionCard.questSymbol.size)
      assertTrue(regionCard.questSymbol.all { it == Symbol.MINERAL })
    }

    /**
     * Tests if all cards are converted without errors
     */
    @Test
    fun `test all cards can be converted without errors`() {
      cards.forEach { cardDTO ->
        assertDoesNotThrow {
          val card = cardDTO.toEntity()
          assertNotNull(card)
        }
      }
    }

    /**
     * Tests if we converted right amount of [SanctuaryCard]s
     */
    @Test
    fun `test sanctuary cards count`() {
      val sanctuaryCards = cards.filter { it.sanctuary }
      assertEquals(45, sanctuaryCards.size)
      sanctuaryCards.forEach { cardDTO ->
        val card = cardDTO.toEntity()
        assertTrue(card is SanctuaryCard)
      }
    }

    /**
     * Tests if we converted right amount of [RegionCard]s
     */
    @Test
    fun `test region cards count`() {
      val regionCards = cards.filter { !it.sanctuary }
      assertEquals(68, regionCards.size)

      regionCards.forEach { cardDTO ->
        val card = cardDTO.toEntity()
        assertTrue(card is RegionCard)
      }
    }

    /**
     * Tests if all night cards are
     * properly flagged
     */
    @Test
    fun `test night cards are properly flagged`() {
      val nightCards = cards.filter { it.time.night }

      nightCards.forEach { cardDTO ->
        val card = cardDTO.toEntity()
        assertTrue(card.night)
      }
    }

    /**
     * Tests if all cards with clues are
     * properly flagged
     */
    @Test
    fun `test cards with clues are properly flagged`() {
      val clueCards = cards.filter { it.clue }

      clueCards.forEach { cardDTO ->
        val card = cardDTO.toEntity()
        assertTrue(card.clue)
      }
    }

    /**
     * Tests if every [QuestType] is present in our card deck
     * and no card is left
     */
    @Test
    fun `test quest types distribution`() {
      val entityCards = cards.map { it.toEntity() }

      val colorsetQuests = entityCards.count { it.quest == QuestType.COLORSET }
      val colorQuests = entityCards.count { it.quest == QuestType.COLOR }
      val symbolQuests = entityCards.count { it.quest == QuestType.SYMBOL }
      val nightQuests = entityCards.count { it.quest == QuestType.NIGHT }
      val clueQuests = entityCards.count { it.quest == QuestType.CLUE }
      val noneQuests = entityCards.count { it.quest == QuestType.NONE }

      // Verify we have different quest types
      assertTrue(colorsetQuests > 0)
      assertTrue(colorQuests > 0)
      assertTrue(symbolQuests > 0)
      assertTrue(nightQuests > 0)
      assertTrue(clueQuests > 0)

      // Total should equal all cards
      assertEquals(cards.size, 
      colorsetQuests + colorQuests + symbolQuests + nightQuests + clueQuests + noneQuests)
    }

  /**
   * This contains all the cards from the imported JSON file
   */
  companion object {
    private lateinit var cards : List<CardDTO> 

    /**
     * This function loads the cards from a JSON file before our tests
     */ 
    @JvmStatic
    @BeforeAll
    fun loadCards() {
      val jsonString = File("src/main/resources/faraway_cards_v2.json").readText()
      cards = Json.decodeFromString(jsonString)
    }
  }

}



