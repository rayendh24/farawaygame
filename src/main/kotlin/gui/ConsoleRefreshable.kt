package gui

import entity.*
import service.*

/**
 * Refreshable that listens to all refreshes and logs them to the console.
 *
 * This can be useful for debugging or for understanding the game state without the need for a GUI.
 */
class ConsoleRefreshable(private val root: RootService) : Refreshable {
    override fun refreshAfterStartGame() {
        println("[Refresh] Start New Game:")

        val game = checkNotNull(root.currentGame) { "No game is currently running." }
        val gameState = checkNotNull(game.currentState) { "No state available." }

        println("- ${gameState.players.size} players")
        println("- ${gameState.players[gameState.currentPlayer% gameState.players.size].name} starts.")
        println()
    }


    override fun refreshAfterEndTurn() {
        println("[Refresh] End Turn:")

        val game = checkNotNull(root.currentGame) { "No game is currently running" }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        println("- ${gameState.players[gameState.currentPlayer% gameState.players.size].name} is now the current player")
        println()
    }

    override fun refreshAfterEndPhase(phase: Phase) {
        println("[Refresh] End Phase:")

        val game = checkNotNull(root.currentGame) { "No game is currently running" }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        println("This is round ${gameState.currentRound}")
        println("This is phase ${gameState.phase}")
        println()
    }

    override fun refreshAfterEndGame(winner: Player?) {
        println("[Refresh] Game Ended:")

        if (winner != null) {
            println("- ${winner.name} has won")
            println("- ${winner.name} has ${winner.score} points!")
        } else {
            println("Draw")
        }

        println()
    }

    override fun refreshAfterUndo() {
        println("[Refresh] Undo:")
        println("- Last move has been undone.")
        println()
    }

    override fun refreshAfterRedo() {
        println("[Refresh] Redo:")
        println("- Last undone move has been redone.")
        println()
    }

    override fun refreshAfterPlayCard(regionCard: RegionCard) {
        println("[Refresh] Played a card:")

        val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        println("- ${gameState.players[gameState.currentPlayer % gameState.players.size].name} has played the card with time ${regionCard.regionTime}.")
        println()
    }

    override fun refreshAfterSelectRegionCard(regionCard: RegionCard) {
        println("[Refresh] Selected a region card:")

        val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        println("- ${gameState.players[gameState.currentPlayer % gameState.players.size].name} " +
                "has selected a region card with ID = ${regionCard.id}")
        println()
    }

    override fun refreshAfterSelectSanctuaryCard(sanctuaryCard: SanctuaryCard) {
        println("[Refresh] Selected a sanctuary card:")

        val game = checkNotNull(root.currentGame) { "No game is currently loaded." }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        println("- ${gameState.players[gameState.currentPlayer % gameState.players.size].name} " +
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