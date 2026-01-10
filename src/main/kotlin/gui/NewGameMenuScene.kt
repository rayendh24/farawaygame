package gui

import entity.FarawayGame
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.visual.ImageVisual


class NewGameMenuScene(private val app: FarawayApplication, private val rootService: RootService) : MenuScene(1920, 1080, ImageVisual("backgrounds/main_background.png")), Refreshable {

    val localButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 697,
        visual = ImageVisual("buttons/localButton.png")
    ).apply{
       onMouseClicked = {
           //app.lobbyScene.setNetworkMode(LobbyMode.LOCAL), 2, NULL)
           //app.showMenuScene(lobbyScene)
       }
    }

    val hostButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 760,
        visual = ImageVisual("buttons/hostButton.png")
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
        visual = ImageVisual("buttons/joinButton.png")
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
        visual = ImageVisual("buttons/loadButton.png")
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
        visual = ImageVisual("buttons/exitButton.png")
    ).apply {
        onMouseClicked = {
            app.exit()
        }
    }

    init {

        addComponents(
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
