package entity
import kotlinx.serialization.Serializable
/**
 * Enum to distinguish between the three possible types of players:
 * local player, remote player and bot
 */
@Serializable
enum class PlayerType {
    LOCAL,
    REMOTE,
    BOT
}
