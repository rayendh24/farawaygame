package service
import entity.*
/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {

  fun refreshAfterStartGame() {}

  fun refreshAfterEndTurn() {}

  fun refreshAfterEndPhase(phase : Phase) {}

  fun refreshAfterEndGame(winner : Player?) {}

  fun refreshAfterPlayCard() : Unit {}

  fun refreshAfterSelectRegionCard(regionCard : RegionCard) {}
  
  fun refreshAfterSelectSanctuaryCard(sanctuaryCard : SanctuaryCard) {}

  fun refreshAfterUndo() {}

  fun refreshAfterRedo() {}

  fun refreshAfterLoadGame() {}

  fun refreshAfterPlayerAdjustment() {}
}
