package gui

import gui.types.LobbyMode
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ImageVisual

/**
 * Contains the components for the menu scene that allows players to 
 * join,host online games and load or create local games
 */
class NewGameMenuScene(
  private val app: FarawayApplication,
  private val rootService: RootService
) : MenuScene(1920, 1080), Refreshable {

    private val sceneBackground = Label(
        width = 1920,
        height = 1080,
        posX = 0,
        posY = 0,
        visual = ImageVisual("backgrounds/main_background.png")
    )


    val localButton = Button(
        width = 475,
        height = 47,
        posX = 722,
        posY = 699,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "LOCAL",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply{
        onMouseClicked = {
            app.lobbyScene.setNetworkMode(LobbyMode.LOCAL, 2, null)
            app.showMenuScene(app.lobbyScene)

        }
    }

    val hostButton = Button(
        width = 475,
        height = 47,
        posX = 722,
        posY = 762,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "HOST",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        onMouseClicked = {
            app.createHostLobbyScene.generateNewCode()
            app.showMenuScene(app.createHostLobbyScene)
        }
    }

    val joinButton = Button(
        width = 475,
        height = 47,
        posX = 722,
        posY = 825,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "JOIN",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        onMouseClicked = {
            app.showMenuScene(app.joinOnlineLobbyScene)
        }
    }

    val loadButton = Button(
        width = 475,
        height = 47,
        posX = 722,
        posY = 887,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "LOAD",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        onMouseClicked = {
            rootService.playerActionService.loadGame()
        }
    }

    val exitButton = Button(
        width = 475,
        height = 47,
        posX = 722,
        posY = 950,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "EXIT",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        onMouseClicked = {
            app.exit()
        }
    }

    init {

        addComponents(sceneBackground,
            localButton,
            hostButton,
            joinButton,
            loadButton,
            exitButton
        )
    }

    /**
     * Hides our menu scene and displays our game scene
     */
    override fun refreshAfterLoadGame(){
        app.hideMenuScene()
        app.showGameScene(app.farAwayScene)
    }

//    fun updateLoadButton(){
//        if(rootService.playerActionService.saveFileExist()){
//            loadButton.isDisabled = false
//        }else{
//            loadButton.isDisabled = true
//        }
//    }

}
