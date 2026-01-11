package service

import kotlinx.serialization.Serializable

/**
 * This is the main class that exactly matches the structure of the whole JSON object.
 * It is used by [CardMappers] to map the data from the JSON files to our entity layer.
 * It uses the other classes below
 */
@Serializable
data class CardDTO(
    val id: Int,
    val sanctuary: Boolean,
    val biome: String,
    val time: TimeDTO,
    val wonders: SymbolCountsDTO,
    val clue: Boolean,
    val quest: QuestDTO? = null
)

/**
 * Handles the time-block in JSON.
 */
@Serializable
data class TimeDTO(
    val night: Boolean,
    val duration: Int
)

/**
 * Handles the wonders-block and the prerequisites-block from the quest.
 */
@Serializable
data class SymbolCountsDTO(
    val mineral: Int = 0,
    val animal: Int = 0,
    val plant: Int = 0
)

/**
 * Handles the "quest" block in JSON.
 */
@Serializable
data class QuestDTO(
    val fame: Int,
    val prerequisites: SymbolCountsDTO,
    val types: List<String> // Can be empty [], single ["night"], or multiple ["biome_green", "biome_yellow"]
)
