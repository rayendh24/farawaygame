package service.bot

import entity.PlayerType
import service.RootService

/**
 * This service manages the execution of bot turns.
 * It acts as a bridge between the bot logic ([BotStrategy]) and the game logic ([RootService]).
 *
 * @param rootService The main service to access the current game and player actions.
 */
class BotService(private val rootService: RootService) {

    /**
     * A map linking difficulty levels to specific bot strategies.
     * Key: Difficulty level (Int). Value: The BotStrategy instance.
     */
    private val strategies: Map<Int, BotStrategy> = mapOf(
        //1 to RandomBot(),
        1 to StrategyBot(),
        2 to SmartBot()
        // we can add more Bot hier as different difficulties later
    )

    /**
     * Checks if the current player is a bot and executes their turn.
     *
     * @return True if a bot action was executed, False if it is a human turn or game is null.
     */
    fun processBotAction(): Boolean {
        val game = rootService.currentGame ?: return false
        val state = game.currentState ?: return false

        val playerIndex = state.currentPlayer % state.players.size
        val player = state.players[playerIndex]

        // 1. Is this player a bot?
        if (player.type != PlayerType.BOT) return false

        // 2. Select strategy
        val difficulty = player.botDifficulty ?: 1
        val botBrain = strategies[difficulty] ?: RandomBot()

        // 3. Make decision
        val actions = botBrain.decide(state, playerIndex)

        // 4. Execute
        if (actions.isEmpty()) return false

        actions.forEach { execute(it) }
        return true
    }

    /**
     * Executes the given bot action by calling the corresponding method in PlayerActionService.
     * Catches exceptions to prevent the game from crashing due to bot errors.
     *
     * @param action The [BotAction] to be executed.
     */
    private fun execute(action: BotAction) {
        val service = rootService.playerActionService
        println("[LOG] Bot action: $action")
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val currentState = checkNotNull(game.currentState) { "There is no game running!" }
        val player = currentState.players[currentState.currentPlayer % currentState.players.size]

        try {
            when (action) {
                is SelectStartingHand -> service.selectStartHand(action.cards, player )
                is PlayRegionCard -> service.playRegionCard(action.card)
                is SelectSanctuaryCard -> service.selectSanctuaryCard(action.card)
                is SelectRegionCard -> service.selectRegionCard(action.card)
                is Pass -> rootService.gameService.endTurn()
            }
        } catch (e: IllegalArgumentException) {
            println("[ERROR] Bot Execution Error: ${e.message}")
            throw e
        }
    }
}
