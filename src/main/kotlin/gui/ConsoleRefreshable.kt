package gui

import entity.*
import service.*
import service.network.ConnectionState

/**
 * Refreshable that listens to all refreshes and logs them to the console.
 *
 * This can be useful for debugging or for understanding the game state without the need for a GUI.
 */
class ConsoleRefreshable(private val root: RootService) : Refreshable {

  /**
   * Prints out information after starting a game from terminal
   */
    override fun refreshAfterStartGame() {
      println("[LOG] Start New Game:")

      val game = checkNotNull(root.currentGame) { "No game is currently running." }
      val gameState = checkNotNull(game.currentState) { "No state available." }

      println("[LOG] ${gameState.players.size} players")
      println("[LOG] ${gameState.players[gameState.currentPlayer% gameState.players.size].name} starts.")
      println("-------------------------------------------------------------------------------------")
    }


    /**
     * Prints out which player is next at the end of the turn
     */
    override fun refreshAfterEndTurn() {
      println("[LOG] End Turn:")

      val game = checkNotNull(root.currentGame) { "No game is currently running" }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      println("[LOG] ${gameState.players[gameState.currentPlayer% gameState.players.size].name} " +
              "is now the current player, if not by phase change the player order changes.")
      println()
    }

    /**
     * Prints out the current round and current phase
     * @param phase current phase
     */
    override fun refreshAfterEndPhase(phase: Phase) {
      println("[LOG] End Phase:")

      val game = checkNotNull(root.currentGame) { "No game is currently running" }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      println("[LOG] This is round ${gameState.currentRound}")
      println("[LOG] This is phase ${gameState.phase}")
      println("[LOG] Player to move ${gameState.players[gameState.currentPlayer % gameState.players.size].name}")
      println("-------------------------------------------------------------------------------------")
    }

    /**
     * Prints out the winner after the game ends
     * @param winner the player who won the game
     */
    override fun refreshAfterEndGame(winner : Player?) {
      println("[LOG] Game Ended:")
      checkNotNull(winner)
      val gameState = checkNotNull(root.currentGame?.currentState)

      println("[LOG] ${winner.name} has won")
      println("[LOG] ${winner.name} had ${winner.score} points!")
      println("-------------------------------------------------------------------------------------")

      for(player in gameState.players) {
        println(" ${player.name} has ${player.score} points, here's the point breakdown:")
        println("-------------------------------------------------------------------------------------")
        val scoreList = root.gameService.calculateScoreBreakdown(player)
        scoreList.forEach { println("\t\t\t $it") }
        println("-------------------------------------------------------------------------------------")
      }
      println()
    }

    /**
     * Prints out whether a move has been undone
     */
    override fun refreshAfterUndo() {
      println("[LOG] Undo:")
      println("[LOG] Last move has been undone.")
      println()
    }

    /**
     * Prints out whether a move has been redone
     */
    override fun refreshAfterRedo() {
      println("[LOG] Redo:")
      println("[LOG] Last undone move has been redone.")
      println()
    }

    /**
     * Prints out the [RegionCard] after a player plays a [RegionCard]
     * @param regionCard [RegionCard] the player played
     */
    override fun refreshAfterPlayCard(regionCard: RegionCard) {
      println("[LOG] Played a card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      println("[LOG] ${gameState.players[gameState.currentPlayer % gameState.players.size].name} " +
              "has played the card with time ${regionCard.regionTime}.")
      println()
    }

    /**
     * Prints the id of the [RegionCard] of the user puts in his/her hand
     * @param regionCard the [RegionCard] player picked from center
     */
    override fun refreshAfterSelectRegionCard(regionCard: RegionCard) {
      println("[LOG] Selected a region card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      println("[LOG] ${gameState.players[gameState.currentPlayer % gameState.players.size].name} " +
      "has selected a region card with ID = ${regionCard.id}")
      println()
    }


    /**
     * Prints the [SanctuaryCard] player selected from [Player.selectableSanctuaryCards]
     * @param sanctuaryCard selected [SanctuaryCard]
     */
    override fun refreshAfterSelectSanctuaryCard(sanctuaryCard: SanctuaryCard) {
      println("[LOG] Selected a sanctuary card:")

      val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
      val gameState = checkNotNull(game.currentState) { "No state available."}

      println("[LOG] ${gameState.players[gameState.currentPlayer % gameState.players.size].name} " +
      "has selected a sanctuary card with ID = ${sanctuaryCard.id}")
      println()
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
