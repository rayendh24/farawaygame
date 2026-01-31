package gui.components

import gui.FarawayApplication
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.*
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual

/**
 * Custom component for the player view in the [gui.LobbyScene].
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

class PlayerSetupView(
    posX: Number,
    posY: Number,
    width: Number,
    height: Number,
    val playerId: Int,
    private val app: FarawayApplication,
) :
    Pane<StaticComponentView<*>>(
        posX = posX,
        posY = posY,
        width = width,
        height = height
    ) {

    var onChanged: ((Int) -> Unit)? = null

    val pawnSize = 120

    val cardWidth = 200
    val cardHeight = 240

    var remotePlayer = false
        set(value){
            field = value
            updatePlayerCard()
        }

     val playerCard = Label(
        posX = this.width / 2 - cardWidth / 2,
        posY = 0,
        width = cardWidth,
        height = cardHeight,
        visual = ColorVisual(
            color = Color(0x664282)
        ).apply {
            style.borderRadius = BorderRadius.LARGE
        }
    )

    val pawn = Label(
        posX = this.width / 2 - pawnSize / 2,
        posY = 60,
        width = pawnSize,
        height = pawnSize,
        visual = ImageVisual("Player_Faces/${playerId + 1}.png")
    )

    val addButton = Label(
        posX = cardWidth + 40,
        posY = cardHeight / 2 - this.height / 2 + cardHeight / 4,
        width = 130,
        height = 130,
        visual = ImageVisual("buttons/plus.png")
    ).apply {
        isVisible = false
    }


    val nameFieldWidth = 155
    val nameFieldHeight = 40

    val nameField = TextField(
        posX = this.width / 2 - nameFieldWidth / 2,
        posY = 10,
        width = nameFieldWidth,
        height = nameFieldHeight,
        visual = ColorVisual(
            color = Color(0xEACC38)
        ).apply {
            isDisabled = false
            style.borderRadius = BorderRadius.MEDIUM
        },
        text = "Player ${playerId + 1}"
    ).apply {
        onTextChanged = {
            onChanged?.invoke(playerId)
        }

    }

    val botName = Label(
        posX = this.width / 2 - nameFieldWidth / 2,
        posY = 10,
        width = nameFieldWidth,
        height = nameFieldHeight,
        visual = ColorVisual(
            color = Color(0xEACC38)
        ).apply {
            style.borderRadius = BorderRadius.MEDIUM
        },
        text = "Bot #${playerId + 1}"
    ).apply {
        isVisible = false
    }

    private val removeButtonSize = 20

    val removeButton = Label(
        posX = this.width - removeButtonSize - 10,
        posY = cardHeight - removeButtonSize - 10,
        width = removeButtonSize,
        height = removeButtonSize,
        visual = ImageVisual("buttons/cross.png")
    ).apply {
        isVisible = false
    }

    val botButtonSize = 60

//    val remoteType = Label(
//        posX = this.width / 2 - 80 / 2,
//        posY = 200,
//        width = 80,
//        height = 80,
//        visual = ImageVisual("lobbyScene/Button_PlayerTypes_Remote_Selected.png")
//    ).apply {
//        isVisible = false
//    }

    var state = 0

    val visuals = listOf(
        "buttons/bot_Deselected.png",
        "buttons/bot_Selected.png",
        "buttons/bot_Hard.png"
    )



    val difficultyButton = Label(
        posX = 10,
        posY = cardHeight - botButtonSize,
        width = botButtonSize,
        height = botButtonSize,
        visual = ImageVisual(visuals[state])
    ).apply {
        onMouseClicked = {
            state = (state + 1) % visuals.size
            visual = ImageVisual(visuals[state])
            updatePlayerCard()
            app.playSound(app.clickSfx)

            onChanged?.invoke(playerId)   // <<< Lobby informieren
        }

    }


    init {
        addAll(
            playerCard,
            pawn,
            removeButton,
            addButton,
            nameField,
            botName,
            difficultyButton,
        )
        updatePlayerCard()
    }

    /**
     * Updates the player card in if the player is a bot
     */
     fun updatePlayerCard() {
        botName.isVisible = this.isVisible && state != 0
        nameField.isVisible = this.isVisible && state == 0

        if (state == 1) botName.text = "Bot #${playerId + 1} easy"
        if (state == 2) botName.text = "Bot #${playerId + 1} hard"

        nameField.isDisabled = remotePlayer

        difficultyButton.visual = ImageVisual(visuals[state])

    }

    /**
     * Resets the player setup view to its default state.
     */
    fun resetToDefault() {
        nameField.text = "Player ${playerId + 1}"
        botName.isVisible = false

        state = 0
        difficultyButton.visual = ImageVisual(visuals[state])

        remotePlayer = false
        visual = Visual.EMPTY
    }
}
