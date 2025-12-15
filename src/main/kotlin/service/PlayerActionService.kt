package service

import entity.*

/**
 * Service layer class providing the logic for the possible actions a player can perform in Faraway.
 *
 * @param rootService The [RootService] instance to access other service methods and the entity layer.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

}
