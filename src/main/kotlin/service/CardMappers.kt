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
    var mappedQuestBiomes = mutableListOf<Biome>()
    var mappedQuestSymbols = listOf<Symbol>()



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
  TODO()
}

/**
 * Help function to convert the read amount of a symbol to a list of symbols
 */
private fun SymbolCountsDTO.toSymbolList(): List<Symbol> {
    TODO()
}