package service.bot

import entity.RegionCard
import entity.SanctuaryCard

/**
 * This sealed class lists all possible actions a bot can perform.
 * It serves as a container for data, containing no logic.
 */
sealed class BotAction

/**
 * Represents the action of passing or doing nothing.
 * Used when the bot waits or cannot perform a valid move.
 */
object Pass : BotAction()

/**
 * Represents the action of selecting the starting hand cards.
 *
 * @param cards The list of 3 RegionCards the bot has chosen to keep.
 */
data class SelectStartingHand(val cards: List<RegionCard>) : BotAction()

/**
 * Represents the action of playing a card from the hand.
 *
 * @param card The RegionCard the bot wants to play.
 */
data class PlayRegionCard(val card: RegionCard) : BotAction()

/**
 * Represents the action of taking a new RegionCard from the available cards (market).
 *
 * @param card The specific RegionCard the bot wants to pick up.
 */
data class SelectRegionCard(val card: RegionCard) : BotAction()

/**
 * Represents the action of selecting a SanctuaryCard.
 *
 * @param card The SanctuaryCard the bot wants to acquire.
 */
data class SelectSanctuaryCard(val card: SanctuaryCard) : BotAction()