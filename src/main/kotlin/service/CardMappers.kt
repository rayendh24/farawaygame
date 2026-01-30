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
    var mappedConditions  = listOf<Symbol>()
    var mappedQuestSymbols = listOf<Symbol>()

    // Does the quest exists?
    val currentQuest = this.quest
    if (currentQuest != null) {
        mappedQuestPoints = currentQuest.fame
        mappedConditions = currentQuest.prerequisites.toSymbolList()

        // Use helper-functions to fill the data
        mappedQuestSymbols = extractQuestSymbol(currentQuest.types)
        mappedQuestType = determineQuestType(currentQuest.types)
        mappedQuestBiomes = extractQuestBiomes(currentQuest.types)
    }

    // Return either SanctuaryCard or RegionCard
    return if (this.sanctuary) {
        SanctuaryCard(
            id = this.id,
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
            id = this.id,
            clue = this.clue,
            questPoints = mappedQuestPoints,
            night = this.time.night,
            regionTime = this.time.duration,
            conditions = mappedConditions,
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
 * Help function that converts any quest.types to corresponding [RegionCard.questSymbol]
 */
private fun extractQuestSymbol(types: List<String>): List<Symbol> {
  return when {
    types.isEmpty() -> listOf()
    types.contains("wonders_plant") -> listOf(Symbol.PLANT)
    types.contains("wonders_animal") -> listOf(Symbol.ANIMAL)
    types.contains("wonders_mineral") -> listOf(Symbol.MINERAL)
    else -> listOf()
  }
}


/**
 * Help function to decide the QuestType based on the list of strings.
 */
private fun determineQuestType(types: List<String>): QuestType {
    return when {
      types.isEmpty() -> QuestType.NONE
      types.contains("biome_all") -> QuestType.COLORSET
      types.contains("night") -> QuestType.NIGHT
      types.contains("clue") -> QuestType.CLUE
      types.any { it.startsWith("biome_") && it != "biome_all" } -> QuestType.COLOR
      types.any { it.startsWith("wonders_") } -> QuestType.SYMBOL
      else -> QuestType.NONE
    }
}

/**
 * Help function to decide what Biome is needed
 */
private fun extractQuestBiomes(types: List<String>): List<Biome> {
    return types
    .filter { it.startsWith("biome_") && it != "biome_all" } 
    .mapNotNull { type ->
      when(type) {
        "biome_blue" -> Biome.BLUE
        "biome_green" -> Biome.GREEN
        "biome_yellow" -> Biome.YELLOW
        "biome_red"   -> Biome.RED
        else         -> null
      }
    }
}
