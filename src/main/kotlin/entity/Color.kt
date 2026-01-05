package entity
import kotlinx.serialization.Serializable
/**
 * Enum to distinguish between the four different colors:
 * blue, red, green, yellow
 */
@Serializable
enum class Color {
    BLUE,
    RED,
    GREEN,
    YELLOW,
    COLORLESS
}
