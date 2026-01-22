package gui

import entity.Player
import service.Refreshable
import service.RootService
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

    private val player1TotalScore = Label(
        width = 89,
        height = 89,
        posX = 704,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val player2TotalScore = Label(
        width = 89,
        height = 89,
        posX = 801,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val player3TotalScore = Label(
        width = 89,
        height = 89,
        posX = 898,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val player4TotalScore = Label(
        width = 89,
        height = 89,
        posX = 994,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val player5TotalScore = Label(
        width = 89,
        height = 89,
        posX = 1090,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val player6TotalScore = Label(
        width = 89,
        height = 89,
        posX = 1187,
        posY = 853,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val allTotalScores = listOf(
        player1TotalScore,
        player2TotalScore,
        player3TotalScore,
        player4TotalScore,
        player5TotalScore,
        player6TotalScore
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

            player1TotalScore,
            player2TotalScore,
            player3TotalScore,
            player4TotalScore,
            player5TotalScore,
            player6TotalScore
        )
    }

    /**
     * Puts the score of each player on the scoreboard
     */
    private fun showPlayerTotalScores() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        allTotalScores.forEachIndexed { index, label ->
            val visible = index < state.players.size
            label.isVisible = visible

            if (visible) {
                label.text = state.players[index].score.toString()
            }
        }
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
        if (winner != null) {
            winnerTextLeft.text = "Winner"
            winnerTextRight.text = "Winner"
            winnerPlayerLeft.text = winner.name
            winnerPlayerRight.text = winner.name
        } else {
            winnerTextLeft.text = "It's a Draw"
            winnerTextRight.text = "It's a Draw"
        }
        showPlayerTotalScores()
    }

}
