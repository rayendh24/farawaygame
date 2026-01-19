package entity
import kotlinx.serialization.Serializable
/**
 * [Player] class represents the players that partake in FarawayGame.
 * @property score is the score players get at the end of the game which determines the winner
 * @property name the name of the player
 * @property botDifficulty is the level of bot (if [type] is [PlayerType.BOT]
 * @property type The player's type - see [PlayerType]
 * @property hand The cards on player's hand
 * @property playerRegionCards the [RegionCard]s player put on their journey path at the start of every turn
 * @property selectableSanctuaryCards the [SanctuaryCard]s player choose after gaining during the their turn
 * @property playedSanctuaryCards the [SanctuaryCard]s player selects during the game 
 * and stays on the left side of journey path
 */
@Serializable
class Player(
  var score : Int = 0,
  val name : String,
  val botDifficulty : Int? = null,
  val type : PlayerType,
  var avatarIndex: Int = 1
) { 

  var playedRegionNr : Int = 0

  val hand : MutableList<RegionCard> = mutableListOf()

  val playedRegionCards : MutableList<RegionCard> = mutableListOf()

  val selectableSanctuaryCards : MutableList<SanctuaryCard> = mutableListOf()

  val playedSanctuaryCards : MutableList<SanctuaryCard> = mutableListOf()



  /**
   * clone() function clone all data in a [Player] object and assigns it to a new [Player] object
   */
  fun clone() : Player {
    val clonedPlayer = Player(
      score                 = this.score,
      name                  = this.name,
      botDifficulty         = this.botDifficulty,
      type                  = this.type
    )
    clonedPlayer.playedRegionNr = this.playedRegionNr
    clonedPlayer.hand.addAll(this.hand)
    clonedPlayer.playedRegionCards.addAll(this.playedRegionCards)
    clonedPlayer.selectableSanctuaryCards.addAll(this.selectableSanctuaryCards)
    clonedPlayer.playedSanctuaryCards.addAll(this.playedSanctuaryCards)
    return clonedPlayer
  }
}
