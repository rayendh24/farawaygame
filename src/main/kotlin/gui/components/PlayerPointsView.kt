package gui.components

import gui.FarawayApplication
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font

/**
 * Custom component for the points for players in [gui.GameFinishedMenuScene]
 *
 * Contains the player pawn as well as buttons for player type and bot difficulty.
 *
 * @param posX The x position of the component.
 * @param posY The y position of the component.
 * @param width The width of the component.
 * @param height The height of the component.
 * @param playerId The index of the player this view is for. 0-3.
 * @param app A reference to the primary [FarawayApplication].
 */
class PlayerPointsView(
    posX: Number,
    posY: Number,
    width: Number,
    val playerId: Int,
    val app: FarawayApplication
) :
    Pane<Label>(
        posX = posX,
        posY = posY,
        width = width,
        height = 890,
    ) {

     val playerName = Label(
        posX = -89,
        posY = 0,
        width = width,
        height = 89,
        text = "name",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound1 = Label(
        posX = 0,
        posY = 0,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound2 = Label(
        posX = 0,
        posY = 89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound3 = Label(
        posX = 0,
        posY = 2*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound4 = Label(
        posX = 0,
        posY = 3*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound5 = Label(
        posX = 0,
        posY = 4*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound6 = Label(
        posX = 0,
        posY = 5*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound7 = Label(
        posX = 0,
        posY = 6*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreRound8 = Label(
        posX = 0,
        posY = 7*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val totalScore = Label(
        posX = 0,
        posY = 9*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val scoreSanctuary = Label(
        posX = 0,
        posY = 8*89,
        width = width,
        height = 89,
        text = "0",
        font = Font(size = 52, color = Color(0x664282), fontWeight = Font.FontWeight.BOLD),
    ).apply {
        isVisible = false
    }

    private val playerAllScores = listOf(
        scoreRound1,
        scoreRound2,
        scoreRound3,
        scoreRound4,
        scoreRound5,
        scoreRound6,
        scoreRound7,
        scoreRound8,
        scoreSanctuary,
        totalScore
    )

    init {
        addAll(playerAllScores)
    }

    /**
     * Updates the score labels in the view based on the provided list of scores.
     *
     * @param scoreList A list of integers representing the scores.
     * The list must contain 9 elements: indices 0-7 correspond to the scores for the 8 rounds,
     * and index 8 corresponds to the score for sanctuaries.
     * The method calculates the total sum automatically.
     */
    fun setScores(scoreList: List<Int>){
        scoreRound1.text = scoreList[0].toString()
        scoreRound2.text = scoreList[1].toString()
        scoreRound3.text = scoreList[2].toString()
        scoreRound4.text = scoreList[3].toString()
        scoreRound5.text = scoreList[4].toString()
        scoreRound6.text = scoreList[5].toString()
        scoreRound7.text = scoreList[6].toString()
        scoreRound8.text = scoreList[7].toString()

        scoreSanctuary.text = scoreList[8].toString()

        val total = scoreList.sum()
        totalScore.text = total.toString()

        playerAllScores.forEach { it.isVisible = true }

    }


}
