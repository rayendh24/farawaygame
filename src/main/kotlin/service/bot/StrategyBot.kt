package service.bot

import entity.*

/**
 * This class contains the function we use to decide what our [StrategyBot]
 * does when it it's their turn
*/
class StrategyBot : BotStrategy {

    /**
     * This function decides what the bot does depending on the [Phase]
     * @param state the cloned [GameState] we use to evaluate the possible actions
     * @param playerIndex the index of the bot in player order
     * @returns a list of [BotAction]s the bot decides to do this turn
    */
    override fun decide(state: GameState, playerIndex: Int): List<BotAction> {
        val player = state.players[playerIndex]
        val actions = mutableListOf<BotAction>()

        when (state.phase) {

            Phase.SELECT_STARTING_HAND -> {
                val best = player.hand
                    .sortedByDescending {
                        BotScoring.startingHandScore(it, player.hand)
                    }
                    .take(3)

                actions += SelectStartingHand(best)
            }

            Phase.PLAY_HAND_CARD -> {
                val lastNr = player.playedRegionCards.lastOrNull()?.regionTime
                val sanctuaryCount = player.playedSanctuaryCards.size

                val best = player.hand.maxBy {
                    BotScoring.playCardScore(it, lastNr, sanctuaryCount)
                }

                actions += PlayRegionCard(best)
            }

            Phase.SELECT_CARDS -> {
                player.selectableSanctuaryCards
                    .maxByOrNull { BotScoring.sanctuaryScore(it, player) }
                    ?.let { actions += SelectSanctuaryCard(it) }

                actions += SelectRegionCard(
                    state.availableRegionCards.maxBy {
                        BotScoring.regionPickScore(it)
                    }
                )
            }
        }

        return actions
    }
}
