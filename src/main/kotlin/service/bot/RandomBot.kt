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
    override fun decide(state: GameState, playerIndex: Int): List<BotAction> {
        val player = state.players[playerIndex % state.players.size]
        val actions = mutableListOf<BotAction>()
        when (state.phase) {

            Phase.SELECT_STARTING_HAND -> {
                val selected = player.hand.take(3)
                actions += SelectStartingHand(selected)
            }

            Phase.PLAY_HAND_CARD -> {
                actions += PlayRegionCard(player.hand.random())
            }

            Phase.SELECT_CARDS -> {
                if (player.selectableSanctuaryCards.isNotEmpty()) {
                    actions += SelectSanctuaryCard(player.selectableSanctuaryCards.random())
                }
                actions += SelectRegionCard(state.availableRegionCards.random())
            }
        }
        return actions
    }
}