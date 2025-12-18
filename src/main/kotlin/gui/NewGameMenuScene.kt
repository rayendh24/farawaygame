package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.visual.ImageVisual

class NewGameMenuScene(private val rootService: RootService) : MenuScene(1920, 1080), Refreshable {


    private val topBanner = Label(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 825,
        visual = ImageVisual("backgrounds/menu_background.svg")
    )

    val localButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 697,
        visual = ImageVisual("buttons/menu_button.svg")
    )

    val hostButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 760,
        visual = ImageVisual("buttons/menu_button.svg")
    )

    val joinButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 823,
        visual = ImageVisual("buttons/menu_button.svg")
    )

    val loadButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 886,
        visual = ImageVisual("buttons/menu_button.svg")
    )

    val exitButton = Button(
        width = 475,
        height = 47,
        posX = 723,
        posY = 949,
        visual = ImageVisual("buttons/menu_button.svg")
    )

    init {
        addComponents(topBanner,
            localButton,
            hostButton,
            joinButton,
            loadButton,
            exitButton
        )
    }

}