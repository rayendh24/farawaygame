package gui

import entity.Player
import gui.components.PlayerPointsView
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * Contains the components for the scene
 * that show the results at the end of the game
 */
class GameFinishedMenuScene(
    private val app: FarawayApplication, private val rootService: RootService
) : MenuScene(background = ColorVisual(255, 255, 255)), Refreshable {

    private val columns = 6
    private val columnWidth = 90
    private val headerHeight = 15
    private val rowHeight = 86
    private val spacing = 8

    private val rowLabels = listOf(
        "1", "2", "3", "4", "5", "6", "7", "8"
    )
    private val paneHeight = 890

    private val playerNameLabels = List(6) { index ->
        Label(
            posX = index * (columnWidth + spacing),
            posY = -25,
            width = columnWidth,
            height = headerHeight +25,
            font = Font(size = 16, color = Color.WHITE, fontWeight = Font.FontWeight.BOLD),
            visual = ColorVisual(Color(0xEB5C20)).apply {
                style.borderRadius = BorderRadius.SMALL
            }
        )
    }

    private val scoreColumnBackgrounds = List(6) { index ->
        Label(
            posX = index * (columnWidth + spacing),
            posY = headerHeight + spacing,
            width = columnWidth,
            height = paneHeight - headerHeight,
            visual = ColorVisual(Color(0xF6C6A5)).apply {
                style.borderRadius = BorderRadius.MEDIUM
                transparency = 0.85
            }
        )
    }

    private val roundLabels = rowLabels.mapIndexed { index, text ->
        Label(
            posX = -60,
            posY = headerHeight + spacing + index * 90,
            width = 50,
            height = rowHeight,
            font = Font(size = 52, color = (Color(0xEB5C20)), fontWeight = Font.FontWeight.BOLD),
            text = text
        )
    }

    private val contentPane = Pane<StaticComponentView<*>>(
        posX = 704,
        posY = 141,
        width = columns * (columnWidth + spacing),
        height = paneHeight
    )

    private val tableBackground = Label(
        posX = -70,
        posY = -125,
        width = columns * (columnWidth + spacing) + 140,
        height = paneHeight + 145,
        visual = ColorVisual(Color(0x4E2A5A)).apply {   // purple
            style.borderRadius = BorderRadius.LARGE
            transparency = 0.85
        }
    )

    private val backgroundImage = Label(
        width = 1920,
        height = 1080,
        visual = ImageVisual("backgrounds/main_background.png").apply { transparency = 0.5 },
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
    ).apply {
        onMouseClicked = {
            app.showMenuScene(app.newGameMenuScene)
        }
    }





    private val allTotalScores = List(6) { index ->
        PlayerPointsView(
            posX = index * (columnWidth + spacing),
            posY = headerHeight + spacing,
            width = columnWidth,
            playerId = index,
            app = app
        )
    }

    private fun setWinnerFace(label: Label, winner: Player, players: List<Player>) {
        val sortedNames = players.map { it.name.trim() }.sorted()
        val avatarIndex = sortedNames.indexOf(winner.name.trim()) + 1
        val safeIndex = if (avatarIndex > 0) avatarIndex else 1

        label.visual = ImageVisual("avatar/$safeIndex.png")
    }

    private val playerFaces = List(6) { index ->
        Label(
            posX = index * (columnWidth + spacing),
            posY = -120,
            width = columnWidth,
            height = columnWidth,
            visual = ColorVisual(Color.TRANSPARENT)
        )
    }


    init {
        addComponents(
            backgroundImage,
            backToMenuButton,
            winnerLabelLeft,
            winnerLabelRight,
            winnerTextLeft,
            winnerTextRight,
            winnerPlayerLeft,
            winnerPlayerRight,
            contentPane
        )

        contentPane.add(tableBackground)
        contentPane.addAll(scoreColumnBackgrounds)
        contentPane.addAll(playerFaces)
        contentPane.addAll(playerNameLabels)
        contentPane.addAll(allTotalScores)
        contentPane.addAll(roundLabels)
    }

    /**
     * Refreshes the according to the winner
     * @param winner the [Player] with the highest points
     */
    override fun refreshAfterEndGame(winner: Player?) {
        val state = checkNotNull(rootService.currentGame?.currentState)
        val players = state.players
        val sortedNames = players.map { it.name.trim() }.sorted()

        state.players.forEachIndexed { index, player ->
            playerNameLabels[index].text = player.name
            allTotalScores[index].setScores(
                rootService.gameService.calculateScoreBreakdown(player)
            )

            val avatarIndex = sortedNames.indexOf(player.name.trim()) + 1
            val safeIndex = if (avatarIndex > 0) avatarIndex else 1

            playerFaces[index].visual =
                ImageVisual("avatar/$safeIndex.png")
        }


        winner?.let {
            winnerPlayerLeft.text = it.name
            winnerPlayerRight.text = it.name
            setWinnerFace(winnerLabelLeft, it, state.players)
            setWinnerFace(winnerLabelRight, it, state.players)
        }
    }

}
