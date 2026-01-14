package gui

import entity.FarawayGame
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ImageVisual


class NewGameMenuScene(private val app: FarawayApplication, private val rootService: RootService) : MenuScene(1920, 1080, ), Refreshable {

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
        posX = 723,
        posY = 697,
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
            //app.lobbyScene.isOnlineMode = false
            //app.showMenuScene(lobbyScene)

        }
    }

    val hostButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 760,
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
            //app.createHostLobbyScene.generateNewCode()
            //app.showMenuScene(createHostLobbyScene)
        }
    }

    val joinButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 823,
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
            //app.showMenuScene(joinOnlineLobbyScene)
        }
    }

    val loadButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 886,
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
            //rootService.playerActionService.loadGame()
        }
    }

    val exitButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 949,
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

//    fun updateLoadButton(){
//        if(rootService.playerActionService.saveFileExist()){
//            loadButton.isDisabled = false
//        }else{
//            loadButton.isDisabled = true
//        }
//    }

}
