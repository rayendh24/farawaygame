package entity
import kotlinx.serialization.Serializable

/**
 * FarawayGame contains all entity information necessary for the entity layer and creates
 * bridge between entity and service layers
 * @property currentState holds the data about players, cards etc. for current game
 * @property undoStack contains the `GameState` objects representing previous states,
 * allowing actions to be undone using [service.PlayerActionService.undo].
 * @property redoStack contains the `GameState` objects that were undone,
 * allowing actions to be redone using [service.PlayerActionService.redo].
 * */
 @Serializable
 class FarawayGame {
   var currentState : GameState? = null
   val redoStack    : MutableList<GameState> = mutableListOf()
   val undoStack    : MutableList<GameState> = mutableListOf()

    /**
     * Whether this game is played online. If currentState is null, isOnlineGame is false
     */
    val isOnlineGame get() = currentState?.players?.any { it.type == PlayerType.REMOTE } ?: false
 }
