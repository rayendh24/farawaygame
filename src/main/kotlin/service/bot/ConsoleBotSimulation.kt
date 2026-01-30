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
    val botDifficulty = 2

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
    fun test3playerAdvCards() {
        root.addRefreshable(ConsoleRefreshable(root))
        root.gameService.startGame(
            players = listOf("Hal", "Glados", "C3PO"),
            playerTypes = listOf(PlayerType.BOT, PlayerType.BOT, PlayerType.BOT),
            botDifficulties = listOf(botDifficulty, botDifficulty, botDifficulty),
            advancedHandCards = true
        )
        runGame()
    }

    /**
     * Tests a 4-player game with no advanced hand cards
     */
    fun test4playerNoAdvCards() {
      root.addRefreshable(ConsoleRefreshable(root))
      root.gameService.startGame(
            players = listOf("Tav","Karlach","Shadowheart","Wyll"),
            playerTypes = listOf(PlayerType.BOT,PlayerType.BOT, PlayerType.BOT, PlayerType.BOT),
            botDifficulties = listOf(botDifficulty,botDifficulty, botDifficulty, botDifficulty),
            advancedHandCards = false
        )
        runGame()
    }
    /**
     * Tests a 5-player game with no advanced hand cards
     */
    fun test5playerNoAdvCards() {
      root.addRefreshable(ConsoleRefreshable(root))
      root.gameService.startGame(
            players = listOf("Spike Spiegel","Solid Snake",
            "Peter Parker","Bob the Builder", "Yu Narukami"),
            playerTypes = listOf(PlayerType.BOT,PlayerType.BOT,
            PlayerType.BOT, PlayerType.BOT, PlayerType.BOT),
            botDifficulties = listOf(botDifficulty,botDifficulty,botDifficulty, botDifficulty, botDifficulty),
            advancedHandCards = false
        )
        runGame()
    }

    /**
     * Tests a 6-player game with advanced hand cards
     */
    fun test6playerAdvCards() {
      root.addRefreshable(ConsoleRefreshable(root))
      root.gameService.startGame(
            players = listOf("Bot1","Bot2","Bot3",
            "Bot4","Bot5","Bot6"),
            playerTypes = listOf(PlayerType.BOT,PlayerType.BOT,PlayerType.BOT,
            PlayerType.BOT, PlayerType.BOT, PlayerType.BOT),
            botDifficulties =
                listOf(botDifficulty,botDifficulty,botDifficulty,botDifficulty, botDifficulty, botDifficulty),
            advancedHandCards = false
        )
        runGame()
    }

    /**
     * starts a game with Strategy bot against Smart bot
     */
    fun testRandomVsStrategy() {
        root.addRefreshable(ConsoleRefreshable(root))
        root.gameService.startGame(
            players = listOf("StrategyBot", "SmartBot"),
            botDifficulties = listOf(1, 2),
            playerTypes = listOf(PlayerType.BOT, PlayerType.BOT),
            advancedHandCards = true
        )
        runGame()
    }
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

        check(gameState.players.all { it.type == PlayerType.BOT })
        { "Tried to run a game with a non-bot player." }

        // Call the bots until the game is over.
        while (root.currentGame != null) {
            root.botService.processBotAction()
        }
    }

}


/**
 * A simple main function to run this test from here
 */
fun main() {
    repeat(10){
        ConsoleBotSimulation().testRandomVsStrategy()
    }

}
