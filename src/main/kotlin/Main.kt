import gui.FarawayApplication
import service.bot.ConsoleBotSimulation

/**
 * Main entry point that starts the [FarawayApplication]
 *
 * Once the application is closed, it prints a message indicating the end of the application.
 * @param args the argument to check if player can start the game with without a GUI with bots
 */
fun main(args: Array<String>) {
  if(args.isEmpty()) {
    FarawayApplication().show()
    return
  }
  when(args[0]) {
    "2" -> ConsoleBotSimulation().test2playerAdvCards()
    "3" -> ConsoleBotSimulation().test3playerAdvCards()
    "4" -> ConsoleBotSimulation().test4playerNoAdvCards()
    "5" -> ConsoleBotSimulation().test5playerNoAdvCards()
    "6" -> ConsoleBotSimulation().test6playerAdvCards()
    else -> error("Unsupported bot mode: ${args[0]}")
  }
}

/**
 * Run a game with bots using the same difficulty. Log each action to the console.
 *
 * @see ConsoleBotSimulation
 */
@Suppress("unused")
private fun testBotWithConsole() {
    ConsoleBotSimulation().test3playerNoAdvCards()
    //ConsoleBotSimulation().test2playerAdvCards()
}
