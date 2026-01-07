package gui

import entity.FarawayGame
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.visual.ImageVisual


class WaitingForHostScene(private val app: FarawayApplication, private val rootService: RootService) : MenuScene(1920, 1080, ImageVisual("backgrounds/main_background.png")), Refreshable {

    val waitingLabel = Label(
        width = 633,
        height = 58,
        posX = 644,
        posY = 691
    )

    val eclipseLabel = Label(
        width = 200,
        height = 200,
        posX = 860,
        posY = 773
    )

    val backButton = Button(
        width = 26,
        height = 24,
        posX = 1866,
        posY = 21,
        visual = ImageVisual("buttons/cross.png")
    ).apply {
        onMouseClicked = {

        }
    }


    init {
        addComponents(
            waitingLabel,
            eclipseLabel,
            backButton
        )
    }

}
