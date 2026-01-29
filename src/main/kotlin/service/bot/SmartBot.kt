package service.bot

import entity.*

/**
 * A "Smart" bot implementation that evaluates moves based on potential score gain.
 *
 * Strategies:
 * 1. Play Phase: Prioritizes cards that trigger Sanctuaries (ascending time) and provide
 * symbols needed by previously played cards (Reverse Scoring Logic).
 * 2. Drafting Phase: Picks cards that fulfill current quests or offer high raw points.
 * 3. Sanctuary Phase: picks the sanctuary that maximizes the total score of the board immediately.
 */
class SmartBot : BotStrategy {

    /**
     * Analyzes the current phase and returns the best calculated action.
     */
    override fun decide(state: GameState, playerIndex: Int): List<BotAction> {
        val player = state.players[playerIndex]
        val actions = mutableListOf<BotAction>()

        when (state.phase) {
            // 1. Select Starting Hand (Advanced Mode)
            // Strategy: Keep the 3 cards with the highest combined potential.
            Phase.SELECT_STARTING_HAND -> {
                val bestCombination = findBestStartingHand(player.hand)
                actions += SelectStartingHand(bestCombination)
            }

            // 2. Play a Card from Hand
            // Strategy: maximize immediate gains (Sanctuary trigger) + future synergies.
            Phase.PLAY_HAND_CARD -> {
                val bestCard = findBestCardToPlay(player)
                actions += PlayRegionCard(bestCard)
            }

            // 3. Select Sanctuary and/or Region Card
            Phase.SELECT_CARDS -> {
                // A. Choose Sanctuary (if eligible)
                // Strategy: Pick the one that increases total score the most.
                if (player.selectableSanctuaryCards.isNotEmpty()) {
                    val bestSanctuary = findBestSanctuary(player)
                    actions += SelectSanctuaryCard(bestSanctuary)
                }

                // B. Choose Region Card
                // Strategy: Pick the card that fits best into the remaining turns.
                val bestRegion = findBestRegionToDraft(state, player)
                actions += SelectRegionCard(bestRegion)
            }
        }
        return actions
    }

    // ====================================================================================
    // DECISION LOGIC
    // ====================================================================================

    /**
     * Evaluates all combinations of 3 cards and returns the best set.
     */
    private fun findBestStartingHand(hand: MutableList<RegionCard>): List<RegionCard> {
        if (hand.size <= 3) return hand

        // Simple Heuristic: Prefer cards with Night/Clues or easy prereqs.
        // For a true "hard" bot, we assume pure potential.
        // We sort by a simple weight: QuestPoints + (Symbols * 2)
        return hand.sortedByDescending { card ->
            val symbolScore = card.symbol.size * 2
            val questScore = if (card.quest != QuestType.NONE) card.questPoints else 0
            val clueScore = if (card.clue) 3 else 0
            symbolScore + questScore + clueScore
        }.take(3)
    }

    /**
     * Evaluates which card in hand is best to play right now.
     */
    private fun findBestCardToPlay(player: Player): RegionCard {
        // If it's the first card, just pick one with good potential or low time (to go first next turn).
        if (player.playedRegionCards.isEmpty()) {
            return player.hand.minByOrNull { it.regionTime } ?: player.hand.first()
        }

        val lastPlayed = player.playedRegionCards.last()

        return player.hand.maxByOrNull { card ->
            var score = 0.0

            // 1. Sanctuary Trigger Bonus
            // If new card time > last card time, we get a sanctuary. Huge Value.
            if (card.regionTime > lastPlayed.regionTime) {
                score += 10.0 // Arbitrary high value for getting a sanctuary
            }

            // 2. Symbol Contribution Bonus
            // Does this card provide symbols that previous cards need?
            // (Reverse scoring: Played cards look "forward" to this card)
            val symbolsProvided = card.symbol
            val neededSymbols = getNeededSymbols(player.playedRegionCards)

            for (sym in symbolsProvided) {
                if (neededSymbols.contains(sym)) score += 3.0
            }

            // 3. Initiative Penalty/Bonus
            // Lower time is generally better for drafting.
            score -= (card.regionTime * 0.05)

            score
        } ?: player.hand.random()
    }

    /**
     * Simulates adding each available sanctuary to the board and picks the one yielding max points.
     */
    private fun findBestSanctuary(player: Player): SanctuaryCard {
        return player.selectableSanctuaryCards.maxByOrNull { sanctuary ->
            // Calculate current score
            val currentScore = calculateSimulatedScore(player.playedRegionCards, player.playedSanctuaryCards)

            // Calculate score IF we add this sanctuary
            val futureSanctuaries = player.playedSanctuaryCards + sanctuary
            val newScore = calculateSimulatedScore(player.playedRegionCards, futureSanctuaries)

            newScore - currentScore
        } ?: player.selectableSanctuaryCards.random()
    }

    /**
     * Evaluates which market card is best to pick up.
     */
    private fun findBestRegionToDraft(state: GameState, player: Player): RegionCard {
        return state.availableRegionCards.maxByOrNull { card ->
            var score = 0.0

            // 1. Does it help existing quests?
            val needed = getNeededSymbols(player.playedRegionCards)
            for (s in card.symbol) {
                if (needed.contains(s)) score += 4.0
            }

            // 2. Is it a high pointer itself?
            score += card.questPoints

            // 3. Does it fit our time curve? (Can we trigger a sanctuary next turn?)
            // We assume we want to play it next.
            if (player.playedRegionCards.isNotEmpty()) {
                val lastPlayedTime = player.playedRegionCards.last().regionTime
                if (card.regionTime > lastPlayedTime) score += 2.0
            }

            score
        } ?: state.availableRegionCards.random()
    }

    // ====================================================================================
    // HELPER / SIMULATION LOGIC
    // ====================================================================================

    /**
     * Returns a list of symbols that currently played cards are "hungry" for.
     */
    private fun getNeededSymbols(playedCards: List<RegionCard>): List<Symbol> {
        val needed = mutableListOf<Symbol>()
        playedCards.forEach { card ->
            // If a card has conditions (prerequisites), add them to needed list
            needed.addAll(card.conditions)

            // If a card is a SYMBOL quest, it wants more of that symbol
            if (card.quest == QuestType.SYMBOL) {
                needed.addAll(card.questSymbol)
            }
        }
        return needed
    }

    /**
     * A simplified version of the GameService calculation logic to simulate scores.
     * Used to evaluate Sanctuaries.
     */
    private fun calculateSimulatedScore(regions: List<RegionCard>, sanctuaries: List<SanctuaryCard>): Int {
        var totalScore = 0

        // 1. Score Regions
        for (i in regions.indices.reversed()) {
            val card = regions[i]

            // Build visibility window
            val visibleCards = mutableListOf<Card>()
            for (j in i until regions.size) visibleCards.add(regions[j])
            visibleCards.addAll(sanctuaries)

            val resources = countResources(visibleCards)

            if (areConditionsMet(card.conditions, resources.symbols)) {
                totalScore += evaluateQuest(card, resources)
            }
        }

        // 2. Score Sanctuaries
        val allCards = regions + sanctuaries
        val totalResources = countResources(allCards)

        for (sanc in sanctuaries) {
            totalScore += evaluateQuest(sanc, totalResources)
        }

        return totalScore
    }

    // --- Mini-Helpers copied/adapted from GameService logic for independence ---

    private data class ResourceCounts(
        val biomes: Map<Biome, Int>,
        val symbols: Map<Symbol, Int>,
        val nightCount: Int,
        val clueCount: Int
    )

    private fun countResources(cards: List<Card>): ResourceCounts {
        val biomeCounts = mutableMapOf<Biome, Int>()
        val symbolCounts = mutableMapOf<Symbol, Int>()
        var night = 0
        var clue = 0

        for (card in cards) {
            if (card.night) night++
            if (card.clue) clue++
            biomeCounts[card.biome] = biomeCounts.getOrDefault(card.biome, 0) + 1
            for (s in card.symbol) symbolCounts[s] = symbolCounts.getOrDefault(s, 0) + 1
        }
        return ResourceCounts(biomeCounts, symbolCounts, night, clue)
    }

    private fun areConditionsMet(conditions: List<Symbol>, available: Map<Symbol, Int>): Boolean {
        if (conditions.isEmpty()) return true
        val required = conditions.groupingBy { it }.eachCount()
        return required.all { (sym, count) -> available.getOrDefault(sym, 0) >= count }
    }

    private fun evaluateQuest(card: Card, res: ResourceCounts): Int {
        return when (card.quest) {
            QuestType.NONE -> card.questPoints
            QuestType.NIGHT -> card.questPoints * res.nightCount
            QuestType.CLUE -> card.questPoints * res.clueCount
            QuestType.COLOR -> {
                val targets = if (card.questBiomes.isNotEmpty()) card.questBiomes else listOf(card.biome)
                targets.sumOf { res.biomes.getOrDefault(it, 0) } * card.questPoints
            }
            QuestType.COLORSET -> {
                val minSet = Biome.entries.filter { it != Biome.NONE }.minOfOrNull { res.biomes.getOrDefault(it, 0) } ?: 0
                card.questPoints * minSet
            }
            QuestType.SYMBOL -> {
                card.questSymbol.sumOf { res.symbols.getOrDefault(it, 0) } * card.questPoints
            }
        }
    }
}