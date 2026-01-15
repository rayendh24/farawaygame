package entity
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Represents the Sanctuary Card
 * @param clue shows whether the card has a clue or not
 * @param questPoints determines the points a player gets if the quest is completed
 * @param night determines whether it's a night card or not
 * @property quest represents the [QuestType] of the card
 * @property questBiomes is the list of colors the quest requires
 * @property symbol is the [Symbol] on the card (if there is one)
 * @property biome is the color of the card
 * @property questSymbol is the list of [Symbol](s) the quest requires
 */
@Serializable
@SerialName("SanctuaryCard")
class SanctuaryCard(
    override val id : Int = 68,
    override val clue: Boolean,
    override val questPoints: Int,
    override val night: Boolean,
    override val quest: QuestType           = QuestType.NONE,
    override val biome :  Biome             = Biome.NONE,
    override val questBiomes: List<Biome>   = listOf(),
    override val symbol: List<Symbol>       = listOf(),
    override val questSymbol : List<Symbol> = listOf(),

    ) : Card()
