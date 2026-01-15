package gui

import entity.Player
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication
import tools.aqua.bgw.util.Font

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

    val newGameMenuScene = NewGameMenuScene(this, rootService)
//
    val createHostLobbyScene = CreateHostLobbyScene(this, rootService)
//
    val joinOnlineLobbyScene = JoinOnlineLobbyScene(this, rootService)
//
//    val lobbyScene = LobbyScene(this, rootService)
//
    val waitingForHostScene = WaitingForHostScene(this, rootService)
//
    val farAwayScene = FarAwayScene(this, rootService)
//    val gameFinishedMenuScene = GameFinishedMenuScene(this, rootService)
//
    init {
        loadFont("font/Inter.ttf", "Inter", Font.FontWeight.EXTRA_BOLD)

        rootService.addRefreshables(
            this,
//            newGameMenuScene,
            createHostLobbyScene,
            newGameMenuScene,
            joinOnlineLobbyScene,
//            lobbyScene,
            waitingForHostScene,
//            farAwayScene,
//            waitingForHostScene,
            farAwayScene,
//            gameFinishedMenuScene
            )

        showMenuScene(newGameMenuScene)
        showGameScene(farAwayScene)
        //showMenuScene(newGameMenuScene)

    }

    override fun refreshAfterStartGame() {
        //showGameScene(farAwayScene)
    }

    override fun refreshAfterEndGame(winner: Player?){
        //showMenuScene(gameFinishedMenuScene)
    }

}