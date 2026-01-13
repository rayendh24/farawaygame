package entity
import kotlinx.serialization.Serializable
/**
 * Enum to distinguish between the three possible games phases (for saving and loading):
 * play a hand card, select a sanctuary card, select a region card
 */
@Serializable
enum class Phase {
    SELECT_STARTING_HAND,
    PLAY_HAND_CARD,
    SELECT_CARDS
}

