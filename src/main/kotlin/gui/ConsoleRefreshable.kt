package gui

import entity.*
import service.*
import service.network.ConnectionState
import org.slf4j.LoggerFactory

/**
 * Refreshable that listens to all refreshes and logs them to the console.
 *
 * This can be useful for debugging or for understanding the game state without the need for a GUI.
 */
class ConsoleRefreshable(private val root: RootService) : Refreshable {

/**
 * Logger object we use to log info, debug and errors
 */
    private val logger = LoggerFactory.getLogger(GameService::class.java)
  /**
   * Prints out information after starting a game from terminal
   */
    override fun refreshAfterStartGame() {
        logger.info("Starting New Game:")

      val game = checkNotNull(root.currentGame) { "No game is currently running." }
      val gameState = checkNotNull(game.currentState) { "No state available." }

      logger.info("{} player(s)", gameState.players.size)
      logger.info("{} starts first", gameState.players[gameState.currentPlayer % gameState.players.size].name)
      logger.info("-------------------------------------------------------------------------------------")
    }


    /**
     * Prints out which player is next at the end of the turn
     */
    override fun refreshAfterEndTurn() {
      logger.info(" End Turn:")

      val game = checkNotNull(root.currentGame) { "No game is currently running" }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      logger.info(" ${gameState.players[gameState.currentPlayer% gameState.players.size].name} " +
              "is now the current player, if not by phase change the player order changes.")
    }

    /**
     * Prints out the current round and current phase
     * @param phase current phase
     */
    override fun refreshAfterEndPhase(phase: Phase) {
      logger.info("End Phase:")

      val game = checkNotNull(root.currentGame) { "No game is currently running" }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      logger.info("This is round {}", gameState.currentRound)
      logger.info("This is phase {}", gameState.phase)
      logger.info("Player to move {}", gameState.players[gameState.currentPlayer % gameState.players.size].name)
      logger.info("-------------------------------------------------------------------------------------")
    }

    /**
     * Prints out the winner after the game ends
     * @param winner the player who won the game
     */
    override fun refreshAfterEndGame(winner : Player?) {
      logger.info("[Game Ended:")
      checkNotNull(winner)
      val gameState = checkNotNull(root.currentGame?.currentState)

      logger.info("{} has won", winner.name)
      logger.info("{} had {} points!", winner.name, winner.score)
      logger.info("-------------------------------------------------------------------------------------")

      for(player in gameState.players) {
          logger.info("{} has these sanctuary cards in his hand with IDs: {}", player.playedSanctuaryCards.forEach { it.id })
          logger.info("{} has played these region cards with IDs: {}", player.playedRegionCards.forEach { it.id })
          logger.info(" {} has {} points, here's the point breakdown:", player.name, player.score)
        logger.info("-------------------------------------------------------------------------------------")
        val scoreList = root.gameService.calculateScoreBreakdown(player)
        scoreList.forEach { logger.info("\t\t\t {}",it) }
        logger.info("-------------------------------------------------------------------------------------")
      }
    }

    /**
     * Prints out whether a move has been undone
     */
    override fun refreshAfterUndo() {
      logger.info(" Undo:")
      logger.info(" Last move has been undone.")
    }

    /**
     * Prints out whether a move has been redone
     */
    override fun refreshAfterRedo() {
      logger.info(" Redo:")
      logger.info(" Last undone move has been redone.")
    }

    /**
     * Prints out the [RegionCard] after a player plays a [RegionCard]
     * @param regionCard [RegionCard] the player played
     */
    override fun refreshAfterPlayCard(regionCard: RegionCard) {
      logger.info(" Played a card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      logger.info("{} has played the card with time {}.", regionCard.regionTime,
                  gameState.players[gameState.currentPlayer % gameState.players.size].name)
    }

    /**
     * Prints the id of the [RegionCard] of the user puts in his/her hand
     * @param regionCard the [RegionCard] player picked from center
     */
    override fun refreshAfterSelectRegionCard(regionCard: RegionCard) {
      logger.info(" Selected a region card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      logger.info("{} has selected a region card with ID = {}",
                  gameState.players[gameState.currentPlayer % gameState.players.size].name, regionCard.id)
    }


    /**
     * Prints the [SanctuaryCard] player selected from [Player.selectableSanctuaryCards]
     * @param sanctuaryCard selected [SanctuaryCard]
     */
    override fun refreshAfterSelectSanctuaryCard(sanctuaryCard: SanctuaryCard) {
      logger.info(" Selected a sanctuary card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      logger.info("{} has selected a sanctuary card with ID = {}",
                  gameState.players[gameState.currentPlayer % gameState.players.size].name, sanctuaryCard.id)
    }



    //    override fun refreshAfterConnectionStateChange(newState: ConnectionState) {
      //        println("[Refresh] Connection State Changed:")
      //        println("- New state: ${newState.name}")
      //        println()
      //    }
      //
      //    override fun refreshAfterPlayerJoined() {
        //        println("[Refresh] Player Joined:")
        //        println("- An online player has joined the game.")
        //        println()
        //    }
        //
        //    override fun showDialog(header: String, message: String, dialogType: DialogType) {
          //        println("[Dialog] Show Dialog:")
          //        println("- Header: $header")
          //        println("- Message: $message")
          //        println("- Type: ${dialogType.name}")
          //        println()
          //    }
        }
