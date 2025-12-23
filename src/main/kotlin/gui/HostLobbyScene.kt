package gui

import gui.components.*
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.core.*
import tools.aqua.bgw.visual.*
import tools.aqua.bgw.dialog.DialogType
import kotlin.math.max

/**
 * Represents an example scene with a greeting label.
 * This scene has a default size of 1920x1080 pixels and a green background.
 */
class HostLobbyScene(
    private val app: SopraApplication,
    private val root: RootService
) : MenuScene(background = ImageVisual("MenuBackground.png")), Refreshable {


//    private val playerBackground = Label(
//        width = 1700,
//        height = 260,
//        posX = 110,
//        posY = 770,
//        visual = ColorVisual(
//            color = Color(0x3A213E)
//        ).apply {
//            style.borderRadius = BorderRadius.LARGE
//        },
//    )

    private val startGameButton = Button(
        width = 220,
        height = 60,
        posX = 850,
        posY = 690,
        text = "Start Game",
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            style.borderRadius = BorderRadius.MEDIUM
        },
    )

    private val advancedButton = Button(
        width = 115,
        height = 45,
        posX = 1085,
        posY = 705,
        text = "Advanced",
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            transparency = 0.5
            style.borderRadius = BorderRadius.MEDIUM
        },
    )


    private val paneWidth = 40 * 4 + 10 + 6 * 200
    private val paneHeight = 260

    private val contentPane = Pane<StaticComponentView<*>>(
        posX = 1920 / 2 - paneWidth / 2,
        posY = 770,
        width = paneWidth,
        height = paneHeight,
        visual = ColorVisual(
            color = Color(0x3A213E)
        ).apply {
            style.borderRadius = BorderRadius.LARGE
        }
    )

    private val playerSetupViews = List(4) { index ->
        val spacing = 30
        val width = 200
        val height = 240
        val distance = width + spacing
        PlayerSetupView(
            posX = 10 + distance * index,
            posY = 10,
            width = width,
            height = height,
            playerId = index,
            app = app
        )
    }


    /**
     * Initializes the scene by setting the background color and adding the label.
     */
    init {
        addComponents(
            contentPane,
            startGameButton,
            advancedButton,
        )

        contentPane.addAll(playerSetupViews)
        if (playerSetupViews.size < 6) {
            playerSetupViews.last().addButton.isVisible = true
        }
    }
}



