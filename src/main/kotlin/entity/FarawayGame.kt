package entity


/**
 * FarawayGame contains all entity information necessary for the entity layer and creates
 * bridge between entity and service layers
 * @property currentState holds the data about players, cards etc. for current game
 * @property undoStack contains the `GameState` objects representing previous states,
 * allowing actions to be undone using [PlayerActionService.undo].
 * @property redoStack contains the `GameState` objects that were undone,
 * allowing actions to be redone using [PlayerActionService.redo].
 * */
 class FarawayGame {
   var currentState : GameState? = null
   val redoStack   : ArrayDeque<GameState> = ArrayDeque()
   val undoStack   : ArrayDeque<GameState> = ArrayDeque()
 }
