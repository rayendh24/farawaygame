package gui.components

import gui.FarawayApplication
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Label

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