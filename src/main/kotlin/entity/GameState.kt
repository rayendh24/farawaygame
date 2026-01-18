package entity
import kotlinx.serialization.Serializable
/**
 * GameState stores all necessary information about the current game
 * @property currentPlayer determines the index of the current player
 * @property phase determines in which phase we are currently
 * @property players is the list of players
 * @property drawPileSanctuary stores all [SanctuaryCard]s we will draw in the game
 * @property drawPileRegion stores all [RegionCard]s we will draw in the game
 * @property availableRegionCards contains the [RegionCard]s players choose from the 
 * center of the board after placing their [RegionCard]s to the journey path
 */
@Serializable
data class GameState(
    var currentPlayer: Int,
    var currentRound: Int,
    var phase: Phase,
    val players: MutableList<Player> = mutableListOf(),
    val drawPileSanctuary: MutableList<SanctuaryCard> = mutableListOf(),
    val drawPileRegion: MutableList<RegionCard> = mutableListOf(),
    val availableRegionCards: MutableList<RegionCard> = mutableListOf()
) {

  /**
   * Clones the current game state and returns a new [GameState] object
   * @returns a [GameState] object
   */
  fun clone() : GameState  {
    val clonedState = GameState(
      currentPlayer = this.currentPlayer,
      phase         = this.phase,
      currentRound  = this.currentRound
    )

      this.players.forEach { player ->
          // Player.clone() must be used to prevent wrong references
          clonedState.players.add(player.clone())
      }
    clonedState.drawPileSanctuary.addAll(this.drawPileSanctuary)
    clonedState.drawPileRegion.addAll(this.drawPileRegion)
    clonedState.availableRegionCards.addAll(this.availableRegionCards)

    return clonedState
  }
}
