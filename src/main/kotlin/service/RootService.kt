package service

import entity.FarawayGame
import service.bot.BotService // WICHTIG: Import für den neuen Service
import service.network.NetworkService

/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 */
class RootService {
    /** Service layer class providing the logic for actions that are not directly related to
     *  a player's actions */
    val gameService = GameService(this)

    /** Service layer class providing the logic for the possible actions a player can
     * perform in Faraway: */
    val playerActionService = PlayerActionService(this)
    /** Service layer class providing the logic for the possible actions a bot can perform
    */
    val botService = BotService(this)

    /**
     * Service layer class providing the logic for the network layer
     */
    val networkService = NetworkService(this)
    /**
     * The currently active game. It can be `null` if it has not yet started.
     */
    var currentGame : FarawayGame? = null

    /**
     * Adds the provided [newRefreshable] to all services connected to the root service.
     */
    fun addRefreshable(newRefreshable: Refreshable) {
        gameService.addRefreshable(newRefreshable)
        playerActionService.addRefreshable(newRefreshable)
        networkService.addRefreshable(newRefreshable)
    }

    /**
     * Adds the provided [newRefreshables] to all services connected to this root service.
     */
    fun addRefreshables(vararg newRefreshables: Refreshable) {
        newRefreshables.forEach { addRefreshable(it) }
    }

}