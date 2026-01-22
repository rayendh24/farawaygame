package gui.components

import gui.FarawayApplication
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label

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
 * @param app A reference to the primary [SopraApplication].
 */
class PlayerPointsView(
    posX: Number,
    posY: Number,
    width: Number,
    height: Number,
    val playerId: Int,
    app: FarawayApplication
) :
    Pane<Label>(
        posX = posX,
        posY = posY,
        width = width,
        height = height,
    ) {

    private val pointslabel = Label(
        posX = posX,
        posY = posY,

    )
}
