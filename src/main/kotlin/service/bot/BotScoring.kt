package service.bot

import entity.*

/**
* This object determines what our bot values while deciding to pick or play a card
*/
object BotScoring {

    /**
     * Used during SELECT_STARTING_HAND
     * @param card the [RegionCard] we are evaluating
     * @param hand players's hand of cards
     * @returns the estimated weighted score we gain if we play the [RegionCard]
     */
    fun startingHandScore(card: RegionCard, hand: List<RegionCard>): Int {
        var score = 0


        if (card.clue) score += 50


        if (card.quest == QuestType.NONE) {
            score += card.questPoints * 3
        }


        if (card.quest == QuestType.SYMBOL) {
            val matches = hand.count {
                it.quest == QuestType.SYMBOL &&
                        it.questSymbol.any { s -> s in card.questSymbol }
            }
            score += matches * 20
        }

        score -= card.conditions.count { it == Symbol.PLANT } * 8
        score -= card.conditions.count { it == Symbol.ANIMAL } * 3

        return score
    }

    /**
     * Used during PLAY_HAND_CARD
     * @param card the [RegionCard] we are evaluating if we want to play
     * @param lastPlayedNr the region time of the last [RegionCard] (if we played any)
     * @param sanctuaryCount the amount of [SanctuaryCard] we played till now
     * @returns the estimated weighted score we gain if we play the given [RegionCard]
     */
    fun playCardScore(
        card: RegionCard,
        lastPlayedNr: Int?,
        sanctuaryCount: Int
    ): Int {
        var score = 0


        score += card.questPoints * 2


        if (lastPlayedNr != null) {
            if (card.regionTime > lastPlayedNr) score += 15
            else score -= 25
        }


        if (card.clue && sanctuaryCount < 3) score += 20

        return score
    }

    /**
     * Used during SELECT_CARDS for sanctuaries
     * @param card the [SanctuaryCard] we are evaluating
     * @param player the current player (bot)
     * @returns the estimated weighted score we gain from selecting this [SanctuaryCard]
     */
    fun sanctuaryScore(card: SanctuaryCard, player: Player): Int {
        var score = 0


        score += card.symbol.size * 10


        card.symbol.forEach { sym ->
            if (player.playedRegionCards.any { sym in it.questSymbol || sym in it.conditions }) {
                score += 8
            }
        }


        if (!player.playedSanctuaryCards.any { it.biome == card.biome }) {
            score += 5
        }

        return score
    }

    /**
     * Used during SELECT_CARDS for region draft
     * @param card the [RegionCard] we plan on choosing
     * @returns the estimated weighted score we get by selecting
     * that [RegionCard] from the middle
     */
    fun regionPickScore(card: RegionCard): Int {
        var score = 0
        if (card.clue) score += 10
        score += card.questPoints * 2
        return score
    }
}
