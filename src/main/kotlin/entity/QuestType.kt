package entity
import kotlinx.serialization.Serializable
/**
 * Enum to distinguish between the different types of quests:
 * clue, color, colorset, night, symbol, none
 */
@Serializable
enum class QuestType {
    CLUE,
    COLOR,
    COLORSET,
    NIGHT,
    SYMBOL,
    NONE
}
