package service

import entity.*

/**
 * It translates the information of a card from the DTO-Classes to the entity logic.
 */
fun CardDTO.toEntity(): Card {
    val mappedBiome = this.biome.toBiomeEnum()
    val mappedSymbols = this.wonders.toSymbolList()

    // Parse the quest logic
    var mappedQuestType = QuestType.NONE
    var mappedQuestPoints = 0
    var mappedQuestBiomes = listOf<Biome>()
    var mappedQuestSymbols = listOf<Symbol>()

    // Does the quest exists?
    val currentQuest = this.quest
    if (currentQuest != null) {
        mappedQuestPoints = currentQuest.fame
        mappedQuestSymbols = currentQuest.prerequisites.toSymbolList()

        // Use helper-functions to fill the data
        mappedQuestType = determineQuestType(currentQuest.types)
        mappedQuestBiomes = extractQuestBiomes(currentQuest.types)
    }

    // Return either SanctuaryCard or RegionCard
    return if (this.sanctuary) {
        SanctuaryCard(
            clue = this.clue,
            questPoints = mappedQuestPoints,
            night = this.time.night,
            quest = mappedQuestType,
            biome = mappedBiome,
            questBiomes = mappedQuestBiomes,
            symbol = mappedSymbols,
            questSymbol = mappedQuestSymbols
        )
    } else {
        RegionCard(
            clue = this.clue,
            questPoints = mappedQuestPoints,
            night = this.time.night,
            regionTime = this.time.duration,
            conditions = emptyList(), // JSON does not strictly have "play conditions", only quest prerequisites
            quest = mappedQuestType,
            questBiomes = mappedQuestBiomes,
            symbol = mappedSymbols,
            biome = mappedBiome,
            questSymbol = mappedQuestSymbols
        )
    }
}


/**
 * Help function to convert the Strings of the JSON File to Biome ENUMS.
 */
private fun String.toBiomeEnum(): Biome {
    return when (this.lowercase()) { // makes the read data lowercase
        "blue" -> Biome.BLUE
        "green" -> Biome.GREEN
        "yellow" -> Biome.YELLOW
        "red" -> Biome.RED
        else -> Biome.NONE
    }
}

/**
 * Help function to convert the read amount of a symbol to a list of symbols
 */
private fun SymbolCountsDTO.toSymbolList(): List<Symbol> {
    val list = mutableListOf<Symbol>()
    repeat(this.mineral) { list.add(Symbol.MINERAL) }
    repeat(this.animal) { list.add(Symbol.ANIMAL) }
    repeat(this.plant) { list.add(Symbol.PLANT) }
    return list
}

/**
 * Help function to decide the QuestType based on the list of strings.
 */
private fun determineQuestType(types: List<String>): QuestType {
    TODO()
}

/**
 * Help function to decide what Biome is needed
 */
private fun extractQuestBiomes(types: List<String>): List<Biome> {
    TODO()
}