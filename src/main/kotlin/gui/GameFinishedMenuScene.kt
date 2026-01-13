package gui

import gui.components.*
import javafx.scene.text.Font.font
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.container.LinearLayout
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


class GameFinishedMenuScene (
    private val app: FarawayApplication,
    private val root: RootService
) : MenuScene(background = ColorVisual(255,255,255)), Refreshable {


    private val backgroundImage = Label(
        width = 1920,
        height = 1080,
        visual = ImageVisual("MenuBackground.png").apply { transparency = 0.5 },
    )


    private val winnerTextLeft = Label(
        width = 300,
        height = 300,
        posX = 150,
        posY = 1080 / 2 - 330,
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
        text = "WINNER"
    )
    private val winnerTextRight = Label(
        width = 300,
        height = 300,
        posX = 1920 - 450,
        posY = 1080 / 2 - 330,
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
        text = "WINNER"
    )

    private val winnerLabelLeft = Label(
        width = 300,
        height = 300,
        posX = 150,
        posY = 1080 / 2 - 150,
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            style.borderRadius = BorderRadius.LARGE
        }
    )

    private val winnerLabelRight = Label(
        width = 300,
        height = 300,
        posX = 1920 - 150 - 300,
        posY = 1080 / 2 - 150,
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            style.borderRadius = BorderRadius.LARGE
        }
    )

    private val backToMenuButton = Button(
        width = 220,
        height = 80,
        posX = 1920 - 230,
        posY = 1080 - 90,
        text = "Back to Menu",
        visual = ColorVisual(
            color = Color(0x664282)
        ).apply {
            style.borderRadius = BorderRadius.MEDIUM
        },
    )

    private val scoreSheet = Label(
        width = 600,
        height = 883.46,
        posX = 1902 / 2 - 500 / 2 - 80,
        posY = 1080 / 2 - 900 / 2,
        visual = ImageVisual("scoreSheet.png")
    )


    init {
        addComponents(
            backgroundImage,
            backToMenuButton,
            winnerLabelLeft,
            winnerLabelRight,
            winnerTextLeft,
            winnerTextRight,
            scoreSheet,
        )
    }

}