import gui.FarawayApplication
import service.bot.ConsoleBotSimulation

/**
 * Main entry point that starts the [FarawayApplication]
 *
 * Once the application is closed, it prints a message indicating the end of the application.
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
  }
}
