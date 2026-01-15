package entity
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Represents the [RegionCard]s players place on their journey path
 * @param clue shows whether the card has a clue or not
 * @param questPoints determines the points a player gets if the quest is completed
 * @param night determines whether it's a night card or not
 * @property quest represents the [QuestType] of the card
 * @property questBiomes is the list of colors the quest requires
 * @property biome is the color of the card
 * @property questSymbol is the list of [Symbol](s) the quest requires
 * @property regionTime 
 * @property conditions is the list of [Symbol]s for conditions
 */
@Serializable
@SerialName("RegionCard")
class RegionCard(
    override val id : Int = 0,
    override val clue: Boolean,
    override val questPoints: Int,
    override val night: Boolean,
    val regionTime: Int,
    val conditions: List<Symbol>            = listOf(),
    override val quest: QuestType           = QuestType.NONE,
    override val questBiomes: List<Biome>   = listOf(),
    override val symbol: List<Symbol>       = listOf(),
    override val biome:  Biome              = Biome.NONE,
    override val questSymbol: List<Symbol>  = listOf(),
) : Card()
