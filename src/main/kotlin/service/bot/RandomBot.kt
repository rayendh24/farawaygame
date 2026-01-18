package service.bot

import entity.*

/**
 * A simple bot implementation that makes random moves.
 * It checks if a move is technically possible before choosing it to prevent errors.
 */
class RandomBot : BotStrategy {

    /**
     * Analyzes the current phase and returns a random valid action.
     *
     * @param state The current GameState.
     * @param playerIndex The index of this bot in the players list.
     * @return A valid [BotAction] (or [Pass] if no action is possible).
     */
    override fun decide(state: GameState, playerIndex: Int): BotAction {
        val player = state.players[playerIndex]

        return when (state.phase) {

            // Phase 1: Choose start cards
            Phase.SELECT_STARTING_HAND -> {
                if (player.hand.size >= 3) {
                    val selected = player.hand.take(3)
                    SelectStartingHand(selected)
                } else {
                    Pass
                }
            }

            // Phase 2: Play a card
            Phase.PLAY_HAND_CARD -> {
                if (player.hand.isNotEmpty()) {
                    PlayRegionCard(player.hand.random())
                } else {
                    Pass
                }
            }

            // Phase 3: Take a card (Sanctuary or Region)
            Phase.SELECT_CARDS -> {
                if (player.selectableSanctuaryCards.isNotEmpty()) {
                    SelectSanctuaryCard(player.selectableSanctuaryCards.random())
                }
                else if (state.availableRegionCards.isNotEmpty()) {
                    SelectRegionCard(state.availableRegionCards.random())
                } else {
                    Pass
                }
            }

            else -> Pass
        }
    }
}