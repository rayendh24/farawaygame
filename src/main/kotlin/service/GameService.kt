package service

import entity.*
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
     * @param botDifficulties A list of all the difficulties for each bot. Can not be empty. Is 0 if it is a human player.
     * @param playerTypes A list of the type of player, whether it's a local or remote player (by network connection) or a bot. Can not be empty.
     * @param advancedHandCards Decides the game mode that is played in. True if it is in advanced mode with 5 cards, false if not.
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException If the gamestate isn't active or initialized.
     * @throws IllegalArgumentException If any parameter is empty or not initialized.
     */
    fun startGame(
        players: List<String>,
        botDifficulties: List<Int>,
        playerTypes: List<PlayerType>,
        advancedHandCards: Boolean
    ) {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val state = checkNotNull(game.currentState) { "There is no game running!" }
        // --- parameter checks ---
        require(players.isNotEmpty()) { "players cannot be empty" }
        require(botDifficulties.isNotEmpty()) { "botDifficulties cannot be empty" }
        require(playerTypes.isNotEmpty()) { "playerTypes cannot be empty" }

        require(players.size == playerTypes.size && players.size == botDifficulties.size) {
            "players, playerTypes and botDifficulties must have the same size"
        }

        for (i in players.indices) {
            if (playerTypes[i] == PlayerType.BOT) {
                require(botDifficulties[i] > 0) { "Bots must have a difficulty > 0" }
            } else {
                require(botDifficulties[i] == 0) { "Human players must have difficulty 0" }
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

            state.players.add(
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
            for (player in state.players) {
                check(state.drawPileRegion.isNotEmpty()) {
                    "Region draw pile empty while dealing start hands"
                }
                player.hand.add(state.drawPileRegion.removeAt(0))
            }
        }

        state.availableRegionCards.clear()
        val middleSize = state.players.size + 1   // adjust if your official rules differ
        repeat(middleSize) {
            check(state.drawPileRegion.isNotEmpty()) { "Region draw pile empty while filling middle." }
            state.availableRegionCards.add(state.drawPileRegion.removeAt(0))
        }


        // Decide which phase you want right after dealing:
        // - If advanced: players must now pick 3 out of 5 (your selectStartHand() should handle that)
        // - If normal: you can begin with PLAY_HAND_CARD immediately
        state.phase = if (advancedHandCards) Phase.SELECT_STARTING_HAND else Phase.PLAY_HAND_CARD

        onAllRefreshables { refreshAfterStartGame() }
    }


    /**
     * Ends the turn active player's turn. The game then immediately switches to the next
    player. If all players were active in the phase, endPhase() is called.
     * Additionally refillSelectableSanctuaryCards() is called if:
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

         val clonedState = state.clone()
        game.undoStack.add(clonedState)

        val players = state.players
        // Index des Spielers, der gerade beendet hat
        val previousIndex = state.currentPlayer % players.size
        val wasLastOnTurn = previousIndex == players.lastIndex

        // nächsten Spieler setzen
        state.currentPlayer = state.currentPlayer + 1

        // refillSelectableSanctuaryCards nach Regeln aufrufen
        when (state.phase) {
            Phase.PLAY_HAND_CARD -> if (wasLastOnTurn) refillSelectableSanctuaryCards()
            Phase.SELECT_CARDS -> if (!wasLastOnTurn) refillSelectableSanctuaryCards()
            else -> {  }
        }

        // Wenn alle Spieler ihre Aktion abgeschlossen haben, Phase beenden
        if (wasLastOnTurn) {
            endPhase()
            return
        }

        // UI aktualisieren
        onAllRefreshables { refreshAfterEndTurn() }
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

         val clonedState = state.clone()
        game.undoStack.add(clonedState)

        when (state.phase) {
            Phase.PLAY_HAND_CARD -> {
                // Ende der PLAY_HAND_CARD-Phase:
                //   direkt zur SELECT_CARDS-Phase wechseln

                state.phase = Phase.SELECT_CARDS
                state.currentPlayer = 0
            }

            Phase.SELECT_CARDS -> {
                // Ende der SELECT_CARDS-Phase:
                // Punkte berechnen und neue Runde / neue mittlere Regionkarten vorbereiten
                calculatePoints()

                state.currentRound = state.currentRound + 1
                state.phase = Phase.PLAY_HAND_CARD
                state.currentPlayer = 0

                // verfügbare Regionkarten auffüllen (Anzahl = players.size + 1)
                state.availableRegionCards.clear()
                val middleSize = state.players.size + 1
                repeat(middleSize) {
                    check(state.drawPileRegion.isNotEmpty()) { "Region draw pile empty while refilling middle." }
                    state.availableRegionCards.add(state.drawPileRegion.removeAt(0))
                }
            }

            else -> {
             //  zur Spiel-Phase zurücksetzen
                state.phase = Phase.PLAY_HAND_CARD
                state.currentPlayer = 0
            }
        }

        // UI aktualisieren
        onAllRefreshables { refreshAfterEndPhase(state.phase) }
    }
    private fun createSanctuaryDrawStack() {
        // Method implementation
    }

    private fun createRegionDrawStack() {
        // Method implementation
    }

    private fun refillSelectableSanctuaryCards() {
        // Method implementation
    }

    private fun calculatePoints() {
        // Method implementation
    }

}