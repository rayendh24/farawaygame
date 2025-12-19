package service

import entity.*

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
        advancedHandCards: BooleanHouss
    ) {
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
            // check ob es schon Spiel aktiv ist
            //ensure a game is aktiv
            val gameState = checkNotNull(rootService.faraway.currentGame){"kein Spiel aktiv"}
            // Get Players and validate
            val players = gameState.players
             if (players.isEmpty()) throw IllegalStateException("keine Spieler ist  vorhanden")

            // index (before increment)
            // previous index
            //  index (vor Erhöhung)
            val previousIndex= gameState.currentPlayerIndex
             // set next player (use modulo to wrap around at end of list)
            // nächsten Spieler setzen (modulo nutzen zwecks Runden bei Ende der Liste)
            gameState.currentPlayerIndex = (previousIndex +1 )% players.size

            // If all players had their turn once, end the phase
            // Wenn alle Spieler einmal dran waren, wird die Phase beendet
            //   (mit return, damit der restliche Code nicht ausgeführt wird)
            if (gameState.currentPlayerIndex == 0) {
                endPhase()
                return
            }

            // Rules for refilling selectable sanctuary cards:
            // - during PLAY_HAND_CARD: refill when the previous player was the last one in their round
            // - during SELECT_CARDS: refill when the previous player was NOT the last one in their round
            // Variant 2: compact condition
            // Regeln zum Auffüllen der auswählbaren Sanctuary-Karten:
            // - während PLAY_HAND_CARD: refill, wenn der vorherige Spieler der letzte auf seiner Runde war
            // - während SELECT_CARDS: refill, wenn der vorherige Spieler nicht der letzte auf seiner Runde war
            // Variante 2: kompakt in einer Bedingung
            if ((gameState.phase == GamePhase.PLAY_HAND_CARD && previousIndex == players.lastIndex) ||
                (gameState.phase == GamePhase.SELECT_CARDS && previousIndex != players.lastIndex)) {
                refillSelectableSanctuaryCards()
            }


            // GUI,Aktualisieren nach dem Zug
            refreshAfterEndTurn(){}
        }        //  implementation der Methode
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
         val faraway = checkNotNull(rootService.currentGame) { "Kein Spiel aktiv" }
         val gameState = checkNotNull(faraway.currentGame) { "Kein Spiel aktiv" }

         // ADVANCED START HAND: Each player receives 5 start region cards and must choose 3
         val players = gameState.players
         if (faraway.advancedHandCards && gameState.currentRound == 0 && players.all { it.hand.isEmpty() }) {
             val players = gameState.players
             if (players.isEmpty()) throw IllegalStateException("Keine Spieler vorhanden")

             // Deal 5 cards to each player if they don't already have them
             for (player in players) {
                 if (player.hand.size < 5) {
                     for (i in 0 until 5) {
                         if (gameState.drawPileRegion.isEmpty()) throw IllegalStateException("Not enough region cards to deal start hands")
                         val card = gameState.drawPileRegion.removeAt(0)
                         player.hand.add(card)
                     }
                 }
             }

             // Enter the start-hand selection phase
             gameState.phase = Phase.SELECT_REGION_CARD
             gameState.currentPlayer = 0
             // Do not continue with normal phase transitions now
             onAllRefreshables { /* UI should show start-hand selection */ }
             return
         }

         // If we are in initial draft phase for advanced mode (choose 3 of 5 start cards)
-        if (faraway.advancedHandCards && gameState.currentRound == 0) {
-            // move from initial draft to first play phase
-            // After every player has chosen their 3 cards, go to PLAY_HAND_CARD
-            gameState.phase = Phase.PLAY_HAND_CARD
-            // prepare draw stacks and set current player to first
-            createRegionDrawStack()
-            createSanctuaryDrawStack()
-            refillSelectableSanctuaryCards()
-            gameState.currentPlayer = 0
-        } else if (gameState.phase == Phase.PLAY_HAND_CARD) {
+        if (gameState.phase == Phase.PLAY_HAND_CARD) {
             // End of play phase: order players by playedRegionNr (higher first)
             gameState.players.sortByDescending { it.playedRegionNr }
             gameState.phase = Phase.SELECT_SANCTUARY_CARD

             createRegionDrawStack()
             refillSelectableSanctuaryCards()
             gameState.currentPlayer = 0
         } else if (gameState.phase == Phase.SELECT_SANCTUARY_CARD) {
             // End of select phase: back to play phase
             gameState.phase = Phase.PLAY_HAND_CARD

             createSanctuaryDrawStack()
             createRegionDrawStack()
             refillSelectableSanctuaryCards()
             gameState.currentPlayer = 0
         } else {
             // Unknown or initial state: set to play phase
             gameState.phase = Phase.PLAY_HAND_CARD
             createRegionDrawStack()
             createSanctuaryDrawStack()
             refillSelectableSanctuaryCards()
             gameState.currentPlayer = 0
         }

         calculatePoints()
         onAllRefreshables { /* refresh after end phase - implement in UI */ }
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