package entity

/**
 * Represents the [RegionCard]s players place on their journey path
 * @param clue shows whether the card has a clue or not
 * @param questPoints determines the points a player gets if the quest is completed
 * @param night determines whether it's a night card or not
 * @property quest represents the [QuestType] of the card
 * @property questColors is the list of colors the quest requires
 * @property color is the color of the card
 * @property questSymbol is the list of [Symbol](s) the quest requires
 * @property regionTime 
 * @property conditions is the list of [Symbol]s for conditions
 */
class RegionCard(
    clue: Boolean,
    questPoints: Int,
    night: Boolean,
    override val quest: QuestType,
    override val questColors: List<Color>,
    override val symbol: List<Symbol>,
    override val color:  Color,
    override val questSymbol: List<Symbol>,
    val regionTime: Int,
    val conditions: List<Symbol>
) : Card(clue, questPoints, night) {}
