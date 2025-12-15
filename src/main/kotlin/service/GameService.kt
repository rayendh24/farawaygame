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
        advancedHandCards: Boolean
    ) {
        // Method implementation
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
        // Method implementation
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
        // Method implementation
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