//import gui.SopraApplication
import gui.FarawayApplication
import service.bot.ConsoleBotSimulation

/**
 * Main entry point that starts the [FarawayApplication]
 *
 * Once the application is closed, it prints a message indicating the end of the application.
 */
fun main() {
    FarawayApplication().show()
//    println("Application ended. Goodbye")
//    testBotWithConsole()
}

/**
 * Run a game with bots using the same difficulty. Log each action to the console.
 *
 * @see ConsoleBotSimulation
 */
@Suppress("unused")
private fun testBotWithConsole() {
    ConsoleBotSimulation().test2playerAdvCards()
}