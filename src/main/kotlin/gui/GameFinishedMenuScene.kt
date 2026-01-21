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


    private val paneWidth = 572
    private val paneHeight = 890

    private val contentPane = Pane<StaticComponentView<*>>(
        posX = 704,
        posY = 141,
        width = paneWidth,
        height = paneHeight,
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


    private val allTotalScores = List(6) { index ->
        val spacing = 8
        val width = 89
        val distance = width + spacing

        PlayerPointsView(
            posX = distance * index,
            posY = 0,
            width = 89,
            playerId = index,
            app = app
        )
    }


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

            contentPane,
        )
        contentPane.addAll(allTotalScores)
    }


    // TODO: Remove the else statement since we have a tiebreaker rule,
    // which means having a draw is impossible
    // TODO: Change winner to a LinkedHashMap to link the player to a list 
    // of points for every card the player played so we can fill 
    // scoreboard accordingly
    /**
     * Refreshes the according to the winner
     * @param winner the [Player] with the highest points
     */
    override fun refreshAfterEndGame(winner: Player?) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        state.players.forEachIndexed { index, player ->
            val scoreList = rootService.gameService.calculateScoreBreakdown(player)
            allTotalScores[index].setScores(scoreList)
        }
        if (winner != null) {
            winnerPlayerLeft.text = winner.name
            winnerPlayerRight.text = winner.name
        }
        println("refresh called")
    }

}
