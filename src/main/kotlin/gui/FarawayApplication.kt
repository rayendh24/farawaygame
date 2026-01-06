package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */

class FarawayApplication : BoardGameApplication("FarAway"), Refreshable {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */

    val rootService: RootService = RootService()

    /**
     * The main game scene displayed in the application.
     */

//    private val newGameMenuScene = NewGameMenuScene(this, rootService)
//
//    private val createHostLobbyScene = CreateHostLobbyScene(this, rootService)
//
//    private val joinOnlineLobbyScene = JoinOnlineLobbyScene(this, rootService)
//
//    private val lobbyScene = LobbyScene(this, rootService)
//
//    private val waitingForHostScene = WaitingForHostScene(this, rootService)
//
//    private val farAwayScene = FarAwayScene(rootService)
//
//    private val gameFinishedMenuScene = GameFinishedMenuScene(this, rootService)
//
//    init {
//        loadFont("font/Rag-Regular.otf")
//    }

}