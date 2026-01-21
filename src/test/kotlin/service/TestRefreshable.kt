package service
import entity.*



/**
 * [Refreshable] implementation that refreshes nothing, but remembers
 * if a refresh method has been called (since last [reset])
 */
class TestRefreshable(val rootService : RootService) : Refreshable {

  var refreshAfterStartGameCalled : Boolean = false
  private set

  var refreshAfterEndPhaseCalled : Boolean = false
  private set

  var refreshAfterEndTurnCalled : Boolean = false
  private set

  var refreshAfterPlayCardCalled : Boolean = false
  private set

  var refreshAfterSelectRegionCardCalled : Boolean = false
  private set

  var refreshAfterSelectSanctuaryCardCalled : Boolean = false
  private set

  var refreshAfterEndGameCalled : Boolean = false
  private set

  var refreshAfterRedoCalled : Boolean = false
  private set

  var refreshAfterUndoCalled : Boolean = false
  private set

  var refreshAfterLoadGameCalled : Boolean = false
  private set

  var refreshAfterPlayerAdjustmentCalled : Boolean = false
  private set

  var winner : Player? = null

  /**
   * resets all called properties to false
  */ 
  fun reset() {
    refreshAfterStartGameCalled                   = false
    refreshAfterEndPhaseCalled                    = false
    refreshAfterEndTurnCalled                     = false
    refreshAfterPlayCardCalled                    = false
    refreshAfterSelectRegionCardCalled            = false
    refreshAfterSelectSanctuaryCardCalled         = false
    refreshAfterEndGameCalled                     = false
    refreshAfterRedoCalled                        = false
    refreshAfterUndoCalled                        = false
    refreshAfterLoadGameCalled                    = false
    refreshAfterPlayerAdjustmentCalled            = false
    winner                                        = null
  }
  /**
   * just sets the refresh value to true for testing
  */ 
  override fun refreshAfterStartGame() {
    refreshAfterStartGameCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */ 
  override fun refreshAfterEndPhase(phase : Phase) {
    refreshAfterEndPhaseCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */ 
  override fun refreshAfterEndTurn() {
    refreshAfterEndTurnCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */ 
  override fun refreshAfterPlayCard(regionCard: RegionCard) {
    refreshAfterPlayCardCalled = true
  }
  /**
   * just sets the refresh value to true for testing
   * @param regionCard the [RegionCard] to select
  */ 
  override fun refreshAfterSelectRegionCard(regionCard : RegionCard) {
    refreshAfterSelectRegionCardCalled = true
  }
  /**
   * just sets the refresh value to true for testing
   * @param sanctuaryCard the [SanctuaryCard] object to select
   * from the stair
  */ 
  override fun refreshAfterSelectSanctuaryCard(sanctuaryCard : SanctuaryCard) {
    refreshAfterSelectSanctuaryCardCalled = true
  }
  /**
   * just sets the refresh value to true for testing
   * @param winner the [Player] object that represents the winner
  */ 
  override 
    fun refreshAfterEndGame(playersWithScores : MutableList<Pair<Player,List<Int>>>) {
    this.winner = playersWithScores[0].first
    refreshAfterEndGameCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */ 
  override fun refreshAfterRedo() {
    refreshAfterRedoCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */
  override fun refreshAfterUndo() {
    refreshAfterUndoCalled = true
  }
  /**
   * just sets the refresh value to true for testing
  */
  override fun refreshAfterPlayerAdjustment() {
    refreshAfterPlayerAdjustmentCalled = true
  }

  /**
   * just sets the refresh value to true for testing
  */
  override fun refreshAfterLoadGame() {
    refreshAfterLoadGameCalled = true
  }

}

