package service.bot

import entity.*
import service.*
import gui.*
import kotlin.checkNotNull

/**
 * This class runs one full game on each board size using bots with identical difficulties and logs the games.
 *
 * The idea is to be able to debug constantly occurring problems in the bot or to supply a means
 * to enter debug mode without needing to start a game using the UI.
 */
class ConsoleBotSimulation {
    /**
     * The current [RootService].
     */
    private val root = RootService()

    // private val helper = BotHelperService(root)

    /**
     * The value of [Player.botDifficulty] for each bot.
     */
    val botDifficulty = 1

    /**
     * Test a 2-player game with advanced hand cards
     */
    fun test2playerAdvCards() {
        root.addRefreshable(ConsoleRefreshable(root))
        root.gameService.startGame(
            players = listOf("Hal", "Glados"),
            playerTypes = listOf(PlayerType.BOT, PlayerType.BOT),
            botDifficulties = listOf(botDifficulty, botDifficulty),
            advancedHandCards = true
        )

        runGame()
    }

    /**
     * Test a 3-player game with advanced hand cards
     */
//    fun test3playerAdvCards() {
//        root.addRefreshable(ConsoleRefreshable(root))
//        root.gameService.startGame(
//            players = listOf("Hal", "Glados", "C3PO"),
//            playerTypes = listOf(PlayerType.BOT, PlayerType.BOT, PlayerType.BOT),
//            botDifficulties = listOf(botDifficulty, botDifficulty, botDifficulty),
//            advancedHandCards = true
//        )
//        runGame()
//    }

    /**
     * Calls [BotService.processBotAction] until the current game is over.
     * A game must have been started beforehand.
     *
     * @throws IllegalStateException if no game has been started.
     * @throws IllegalStateException if one of the players wasn't a bot.
     */
    private fun runGame() {
        val game = checkNotNull(root.currentGame) { "No game is currently running." }
        val gameState = checkNotNull(game.currentState) { "No state available."}

        check(gameState.players.all { it.type == PlayerType.BOT }) { "Tried to run a game with a non-bot player." }

        // Call the bots until the game is over.
        while (root.currentGame != null) {
            root.botService.processBotAction()
        }
    }

}