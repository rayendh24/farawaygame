package gui

import entity.Player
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

//    private val newGameMenuScene = NewGameMenuScene(rootService)
//
//    private val createHostLobbyScene = CreateHostLobbyScene(rootService)
//
//    private val joinOnlineLobbyScene = JoinOnlineLobbyScene(rootService)
//
//    private val lobbyScene = LobbyScene(rootService)
//
//    private val waitingForHostScene = WaitingForHostScene(rootService)
//
//    private val farAwayScene = FarAwayScene(rootService)
//
//    private val gameFinishedMenuScene = GameFinishedMenuScene(rootService)
//
    init {
        loadFont("font/Rag-Regular.otf")

        rootService.addRefreshable(this)

//        newGameMenuScene.localButton.onMouseClicked = {
//            //this.showMenuScene()
//        }
//
//        newGameMenuScene.hostButton.onMouseClicked = {
//            //this.showMenuScene()
//        }
//
//        newGameMenuScene.joinButton.onMouseClicked = {
//            //this.showMenuScene(joinOnlineLobbyScene)
//        }
//
//        newGameMenuScene.loadButton.onMouseClicked = {
//
//        }
//
//        newGameMenuScene.exitButton.onMouseClicked = {
//            this.exit()
//        }
//
//        this.showMenuScene(newGameMenuScene)
    }

    override fun refreshAfterStartGame(){
        //this.showGameScene(farAwayScene)
        //this.hideMenuScene()
    }

    override fun refreshAfterEndGame(winner: Player?) {
        //this.showMenuScene()
    }



}