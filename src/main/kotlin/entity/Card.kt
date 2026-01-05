package entity
import kotlinx.serialization.Serializable
/**
 * Abstract class Card shapes the baseline of the [SanctuaryCard] and [RegionCard]
 * @property clue shows whether the card contains a clue
 * @property questPoints the amounts of points player get for fullfilling the quest 
 * @property night determines whether it's a night card
 * @property quest the type of quest associated with this card
 * @property questColors the list of colors associated with this card for the quest
 * @property symbol a list of [Symbol]s on the card
 * @property questSymbol the list of symbol(s) associated with this card for the quest
 */
@Serializable
abstract class Card() {
    abstract val clue: Boolean
    abstract val questPoints: Int
    abstract val night: Boolean
    abstract val color : Color
    abstract val quest: QuestType
    abstract val questColors: List<Color>
    abstract val symbol: List<Symbol>
    abstract val questSymbol : List<Symbol>
}
