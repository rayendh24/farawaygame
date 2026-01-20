package service.bot

import entity.GameState

/**
 * This interface defines the structure for a bot logic ("brain").
 * Any bot implementation must follow this blueprint.
 */
interface BotStrategy {

    /**
     * Calculates the next move for the bot based on the current game state.
     *
     * @param state The current GameState containing all game information (players, cards, phase).
     * @param playerIndex The index of the bot in the player list, so the bot knows who it is.
     * @return A [BotAction] object representing the decision the bot has made.
     */
    fun decide(state: GameState, playerIndex: Int): List<BotAction>
}