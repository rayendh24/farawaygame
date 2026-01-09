package entity
import kotlinx.serialization.Serializable

/**
 * Enum to distinguish between the three different types of symbols:
 * mineral, animal, plant
 */
@Serializable
enum class Symbol {
    MINERAL,
    ANIMAL,
    PLANT
}
