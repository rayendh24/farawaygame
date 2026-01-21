package service

import entity.*
import kotlinx.serialization.json.Json
import kotlin.checkNotNull
/**
 * Service layer class providing the logic for actions that are not directly related to
 * a player's actions
 *
 * @param rootService The [RootService] instance to access other service methods or the entity layer
 */
class GameService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Starts the game with all values that the player input during the menu.
     *
     * Preconditions:
     * - There can't be another game running if this method is called.
     * - All parameters have to be filled in so the game can start correctly.
     *
     * Postconditions:
     * - The gamestate changes to active and the game is initialized and started.
     * - `refreshAfterStartGame` is called so the GUI knows the game has started.
     *
     * @param players A list of all the players. Can not be empty and has to be in order of the first turns (or random).
     * @param botDifficulties A list of all the difficulties for each bot. Is null if it is a human player.
     * @param playerTypes A list of the type of player (LOCAL,REMOTE,BOT). Can not be empty.
     * @param advancedHandCards Decides the game mode that is played in. True if it is in advanced mode, false if not.
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException If [RootService.currentGame] is not null
     * @throws IllegalArgumentException If any parameter is empty or not initialized.
     */
    fun startGame(
        players: List<String>,
        botDifficulties: List<Int?>, // Since players' botDifficulty are null, list elements should be nullable
        playerTypes: List<PlayerType>,
        advancedHandCards: Boolean
    ) {
        // Having a notNull check is detrimental here, 
        // since we want our currentGame and currentState to be null at start
        check(rootService.currentGame == null) { "There should be no active game!" }
        require(players.isNotEmpty()) { "players cannot be empty" }
        require(botDifficulties.isNotEmpty()) { "botDifficulties cannot be empty" }
        require(playerTypes.isNotEmpty()) { "playerTypes cannot be empty" }

        require(players.size == playerTypes.size &&
                players.size == botDifficulties.size) {
            "players, playerTypes and botDifficulties must have the same size"
        }

        for (i in players.indices) {
            if (playerTypes[i] == PlayerType.BOT) {
                checkNotNull(botDifficulties[i]) { "Bots must have a difficulty > 0" }
            } else {
                check(botDifficulties[i] == null) { "Human players must have difficulty null" }
            }
        }

        // create fresh game state
        val newGame = FarawayGame()
        val newState = GameState(
            currentPlayer = 0,
            currentRound = 1,
            phase = Phase.PLAY_HAND_CARD
        )



        newGame.currentState = newState
        rootService.currentGame = newGame
        // fill draw piles (these methods must fill state.drawPileRegion / state.drawPileSanctuary)
        createRegionDrawStack()
        createSanctuaryDrawStack()

        // create and add players to state
        for (i in players.indices) {
            val type = playerTypes[i]
            val diff: Int? = if (type == PlayerType.BOT) botDifficulties[i] else null

            newState.players.add(
                Player(
                    name = players[i],
                    type = type,
                    botDifficulty = diff
                )
            )
        }

        // deal start hands from region draw pile
        val cardsPerPlayer = if (advancedHandCards) 5 else 3

        repeat(cardsPerPlayer) {
            for (player in newState.players) {
                check(newState.drawPileRegion.isNotEmpty()) {
                    "Region draw pile empty while dealing start hands"
                }
                player.hand.add(newState.drawPileRegion.removeAt(0))
            }
        }

        newState.availableRegionCards.clear()
        val middleSize = newState.players.size + 1
        repeat(middleSize) {
            check(newState.drawPileRegion.isNotEmpty()) { "Region draw pile empty while filling middle." }
            newState.availableRegionCards.add(newState.drawPileRegion.removeAt(0))
        }


        // Decide which phase you want right after dealing:
        // - If advanced: players must now pick 3 out of 5 (your selectStartHand() should handle that)
        // - If normal: you can begin with PLAY_HAND_CARD immediately
        newState.phase = if (advancedHandCards) Phase.SELECT_STARTING_HAND else Phase.PLAY_HAND_CARD

        newGame.currentState = newState
        rootService.currentGame = newGame

        onAllRefreshables { refreshAfterStartGame() }
    }


    /**
     * Ends the turn active player's turn. The game then immediately switches to the next
    player. If all players were active in the phase, endPhase() is called.
     * Additionally, refillSelectableSanctuaryCards() is called if:
     * - during PLAY_HAND_CARD, the player is the last one on their turn
     * - during SELECT_CARDS, the player is not the last one on their turn
     *
     * Prerequisites:
     * - The current player must have completed their action (e.g. taking a card).
     *
     * Postconditions:
     * - The `currentPlayerIndex` is increased.
     * - The next player in the list is now active.
     * - If all players have had their turn, the current phase is ended. And
     * endPhase() is called.
     * - refillSelectableSanctuaryCards() is called if:
     *   - during PLAY_HAND_CARD, the player is the last one on their turn
     *   - during SELECT_CARDS, the player is not the last one on their turn
     *
     * @returns This method has no return value
     */
    fun endTurn() {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }
        require(state.players.isNotEmpty()) { "There are no players in the game!" }

        val players = state.players
        // Get the index of the current player in the list, to deduce later if he was the last player
        val previousIndex = state.currentPlayer % players.size
        val wasLastOnTurn = previousIndex == players.lastIndex

        // Set next player
        state.currentPlayer += 1

        // Call refillSelectableSanctuaryCards according to the rules
        when (state.phase) {
            Phase.PLAY_HAND_CARD -> if (wasLastOnTurn) refillSelectableSanctuaryCards()
            Phase.SELECT_CARDS -> if (!wasLastOnTurn) refillSelectableSanctuaryCards()
            else -> {}
        }

        onAllRefreshables {refreshAfterEndTurn()}

        // The redoStack needs to be cleared, when a move has been done
        game.redoStack.clear()

        // End phase, if all players did their action
        if (wasLastOnTurn) {
            endPhase()
            return
        }


    }

    /**
     * Switches from the current phase to the next one.
     * The game always proceeds in two phases, except for an additional phase
     * in the beginning:
     * 0. Choose 3 region cards from the available 5 (in advanced mode).
     * 1. Play a region card.
     * 2. Select a sanctuary card and a region card.
     *
     * Preconditions:
     * - All players must have finished what they are supposed to do in the current phase.
     *
     * Postconditions:
     * - The next phase is now active.
     * - If the phase to be ended is PLAY_HAND_CARD, then the player order is calculated
     * according to the players' playedRegionNr and the order of the players in
     * [GameState.players] is changed.
     * @returns This method has no return value
     */
    fun endPhase() {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }
        require(state.players.isNotEmpty()) { "There are no players in the game!" }
        val currentPlayerIndex = state.currentPlayer % state.players.size
        require(currentPlayerIndex == 0) { "Not all players did their action" }

        if (state.players.all { it.playedRegionCards.size == 8 } && state.phase == Phase.SELECT_CARDS) {
            endGame()
            return
        }

        when (state.phase) {
            Phase.PLAY_HAND_CARD -> {
                state.phase = Phase.SELECT_CARDS

                // Change the order of the list of players
                state.players.sortBy { it.playedRegionNr }
                state.currentPlayer = 0
            }

            Phase.SELECT_CARDS -> {
                // End of SELECT_CARDS-Phase:
                // Prepare new round with the region cards in center
                state.currentRound += 1
                state.phase = Phase.PLAY_HAND_CARD
                state.currentPlayer = 0

                state.drawPileRegion.add(state.availableRegionCards.removeLast())
                val middleSize = state.players.size + 1
                repeat(middleSize) {
                    state.availableRegionCards.add(state.drawPileRegion.removeAt(0))
                }
            }

            else -> {
                // End of SELECT_START_HAND-Phase:
                state.phase = Phase.PLAY_HAND_CARD
                state.currentPlayer = 0
            }
        }

        // Refresh UI
        onAllRefreshables { refreshAfterEndPhase(state.phase) }
    }


    private fun endGame() {  
      val game = checkNotNull(rootService.currentGame) { "No game running" }
      val state = checkNotNull(game.currentState) { "No game state" }

      // calculate final scores
      val playersWithScores = calculatePoints()

      playersWithScores.sortWith(
        compareByDescending<Pair<Player, List<Int>>> { it.first.score }
        .thenBy { pair ->
          pair.first.playedRegionCards.minOf { it.regionTime }
        }
      )
      onAllRefreshables { refreshAfterEndGame(playersWithScores) }
      //Reset current game to null after refreshing
      rootService.currentGame = null


    }


    /**
     * loads the sanctuary cards from a JSON file and fills the drawPileSanctuary.
     */
    private fun createSanctuaryDrawStack() {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }

        val resource = checkNotNull(javaClass.getResource("/faraway_cards_v2.json")){
            "Could not find faraway_cards_v2.json in resources"
        }
        val jsonContent = resource.readText()

        val cardDtos = Json.decodeFromString<List<CardDTO>>(jsonContent)

        val sanctuaryCards : List<SanctuaryCard> = cardDtos
        .filter { it.sanctuary }
        .mapNotNull { it.toEntity() as SanctuaryCard }
        .shuffled()

        state.drawPileSanctuary.addAll(sanctuaryCards)

    }

    private fun createRegionDrawStack() {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }

        val resource = checkNotNull(javaClass.getResource("/faraway_cards_v2.json")){
            "Could not find faraway_cards_v2.json in resources"
        }
        val jsonContent = resource.readText()

        val cardDtos = Json.decodeFromString<List<CardDTO>>(jsonContent)

        val regionCards : List<RegionCard> = cardDtos
        .filter { !it.sanctuary }
        .mapNotNull { it.toEntity() as RegionCard }
        .shuffled()

        state.drawPileRegion.addAll(regionCards)

    }

    /**
     * Fills the selectableSanctuaryCards pile of the player for him to choose sanctuary cards
     */
    private fun refillSelectableSanctuaryCards() {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }

        val player = state.players[state.currentPlayer % state.players.size]
        val playedRegions = player.playedRegionCards

        if(playedRegions.size < 2) return

        val currentCard = playedRegions[playedRegions.size - 1]
        val previousCard = playedRegions[playedRegions.size - 2]

        if(currentCard.regionTime > previousCard.regionTime){

            var cardsToDraw = 1

            cardsToDraw += player.playedRegionCards.count {it.clue}
            cardsToDraw += player.playedSanctuaryCards.count {it.clue}

            repeat(cardsToDraw) {
                if (state.drawPileSanctuary.isNotEmpty()){
                    player.selectableSanctuaryCards.add(state.drawPileSanctuary.removeAt(0))
                }
            }
        }

    }

    /**
     * Calculates and updates the final score for all players.
     * It uses [calculateScoreBreakdown] to get the detailed list, then sums it up.
     */
    private fun calculatePoints() : MutableList<Pair<Player,List<Int>>> {
        val game = checkNotNull(rootService.currentGame) { "Game not initialized" }
        val state = checkNotNull(game.currentState) { "No game running" }
        val playerScorePairs : MutableList<Pair<Player,List<Int>>> = mutableListOf()
        for (player in state.players) {

            require(player.playedRegionCards.size == 8) {
                "Player ${player.name} must have exactly 8 region cards"
            }

            val scoreList = calculateScoreBreakdown(player)

            player.score = scoreList.sum()
            playerScorePairs.add(Pair(player,scoreList))
        }
        return playerScorePairs
    }
    /**
     * Calculates the individual score for every card played by the player.
     *
     * The GUI can call this method to get the list of points (Region 1..8, then Sanctuaries)
     * without needing to store this list in the Player entity.
     *
     * @param player The player to calculate scores for.
     * @return A List<Int> containing the points for each card in calculation order.
     */
    internal fun calculateScoreBreakdown(player: Player): List<Int> {
        val scoreList = mutableListOf<Int>()
        val regions = player.playedRegionCards
        val sanctuaries = player.playedSanctuaryCards
            // 1. Score Region Cards (Reverse Order 8 downTo 1)
            for (i in 7 downTo 0) {

                val card = regions[i]

                // Only RegionCards played after the current one are used for calculating points
                // The window contains these cards and all SanctuaryCards.
                val window = mutableListOf<Card>()
                for (j in i..7) window.add(regions[j])
                window.addAll(sanctuaries)

                //Gather resources from visible cards
                val resources = countResources(window)

                var points = 0
                if(areConditionsMet(card.conditions, resources.symbols)){
                    points += evaluateQuest(card, resources)
                }
                scoreList.add(points)
            }

            // 2. Score Sanctuary Cards
            // Visibility: All region cards + All sanctuaries
            val allCards = mutableListOf<Card>()
            allCards.addAll(regions)
            allCards.addAll(sanctuaries)

            val totalResources = countResources(allCards)

            var points = 0
            for (sanctuary in sanctuaries) {

                // Sanctuaries usually have no conditions, but the helper handles empty lists
                if (areConditionsMet(sanctuary.symbol, totalResources.symbols)){
                    points += evaluateQuest(sanctuary, totalResources)
                }
            }
            // Since we only have one spot for sanctuaries, we add the sum of it to the scoreList
           scoreList.add(points)
           return scoreList
        }
    }

    /**
     * Data class to hold aggregated counts of resources to avoid passing multiple maps.
     */
    private data class ResourceCounts(
        val biomes: Map<Biome, Int>,
        val symbols: Map<Symbol, Int>,
        val nightCount: Int,
        val clueCount: Int
    )

    /**
     * Iterates through a list of cards and counts all relevant resources.
     */
    private fun countResources(cards: List<Card>): ResourceCounts {
        val biomeCounts = mutableMapOf<Biome, Int>()
        val symbolCounts = mutableMapOf<Symbol, Int>()
        var night = 0
        var clue = 0

        for (card in cards) {
            if (card.night) night++
            if (card.clue) clue++

            // Count Biome
            biomeCounts[card.biome] = biomeCounts.getOrDefault(card.biome, 0) + 1

            // Count Symbols (a card can have multiple symbols)
            for (symbol in card.symbol) {
                symbolCounts[symbol] = symbolCounts.getOrDefault(symbol, 0) + 1
            }
        }

        return ResourceCounts(biomeCounts, symbolCounts, night, clue)
    }

    /**
     * Helper: Verifies if the available symbols meet the required conditions.
     */
    private fun areConditionsMet(conditions: List<Symbol>, availableSymbols: Map<Symbol, Int>): Boolean {
        if (conditions.isEmpty()) return true

        // Map the conditions list to a count map (e.g. [MINERAL, MINERAL] -> {MINERAL=2})
        val requiredCounts = mutableMapOf<Symbol, Int>()
        for (sym in conditions) {
            requiredCounts[sym] = requiredCounts.getOrDefault(sym, 0) + 1
        }

        // Check if available symbols are sufficient
        return requiredCounts.all { (symbol, amountNeeded) ->
            availableSymbols.getOrDefault(symbol, 0) >= amountNeeded
        }
    }

    /**
     * Helper: Calculates points for a specific card based on its QuestType.
     */
    private fun evaluateQuest(card: Card, resources: ResourceCounts): Int {
        return when (card.quest) {
            QuestType.NONE -> card.questPoints

            QuestType.NIGHT -> card.questPoints * resources.nightCount

            QuestType.CLUE -> card.questPoints * resources.clueCount

            QuestType.COLOR -> {
                // Support for multi-biome quests (e.g. Green AND Blue).
                // If questBiomes is empty, fall back to the card's own biome.
                val biomesToCount = if (card.questBiomes.isNotEmpty()) card.questBiomes else listOf(card.biome)


                var sum = 0
                for (b in biomesToCount) {
                    sum += resources.biomes.getOrDefault(b, 0)
                }
                card.questPoints * sum
            }

            QuestType.COLORSET -> {
                // Find the minimum count among all biomes (excluding NONE)
                val sets = Biome.entries
                    .filter { it != Biome.NONE }
                    .minOf { biome -> resources.biomes.getOrDefault(biome, 0) }
                card.questPoints * sets
            }

            QuestType.SYMBOL -> {
                var symbolSum = 0
                for (targetSymbol in card.questSymbol) {
                    symbolSum += resources.symbols.getOrDefault(targetSymbol, 0)
                }
                card.questPoints * symbolSum
            }
        }
    }

