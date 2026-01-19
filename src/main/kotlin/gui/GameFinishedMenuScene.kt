package gui

import service.Refreshable
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual


class GameFinishedMenuScene(
) : MenuScene(background = ColorVisual(255, 255, 255)), Refreshable {


    private val backgroundImage = Label(
        width = 1920,
        height = 1080,
        visual = ImageVisual("backgrounds/main_Background.png").apply { transparency = 0.5 },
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

    private val winnerPlayerLeft = Label(
        width = 300,
        height = 150,
        posX = 150,
        posY = 630,
        font = Font(size = 32, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
        text = "Player ... "
    )

    private val winnerPlayerRight = Label(
        width = 300,
        height = 150,
        posX = 1920 - 450,
        posY = 630,
        font = Font(size = 32, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
        text = "Player ... "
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


    private val scoreSheetBackground = Label(
        width = 632,
        height = 992,
        posX = 654,
        posY = 49,
        visual = ColorVisual(Color(0x664282))
            .apply {
                style.borderRadius = BorderRadius.LARGE
                transparency = 0.9
            },
    )


    private val scoreSheet = Label(
        width = 612,
        height = 972,
        posX = 664,
        posY = 59,
        visual = ImageVisual("scoreSheet.png")
    )


    init {
        addComponents(
            backgroundImage,
            scoreSheetBackground,
            backToMenuButton,
            winnerLabelLeft,
            winnerLabelRight,
            winnerTextLeft,
            winnerTextRight,
            winnerPlayerRight,
            winnerPlayerLeft,
            scoreSheet,
        )
    }

}