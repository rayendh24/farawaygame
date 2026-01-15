package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.layoutviews.GridPane
import tools.aqua.bgw.core.BoardGameApplication.Companion.loadFont
import tools.aqua.bgw.visual.ImageVisual



class FarAwayScene(rootService1: FarawayApplication, private val rootService: RootService) : BoardGameScene(1920, 1080), Refreshable {

    val openInventorySfx = listOf(
        "sounds.UI/OpenPlayerInventory.mp3"
    )

    val playCardSfx = listOf(
        "sounds.UI/PlayCard.mp3"
    )


    private val backGround = Label(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080
    ).apply {
        visual = ImageVisual("backgrounds/GameBackground.png")
    }

    private val titleBanner = Label(
        posX = 1303,
        posY = 24,
        width = 527,
        height = 116
    ).apply {
        visual = ImageVisual("backgrounds/titlebanner.png")
    }

    /**
     * playerInventoryOverlay overlay and all its components that are hidden before bottom press.
     */
    private val playerInventoryOverlay = Pane<StaticComponentView<*>>(
        posX = 0,
        posY = 165,
        width = 1920,
        height = 915,
        visual = ColorVisual(Color(172, 172, 172, 220))
    ).apply {
        isVisible = false
    }

    private val playerStory = Label(
        posX = 69,
        posY = 52,
        width = 339,
        height = 60,
        text = "PLAYER STORY"
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val playerSanctuaries = Label(
        posX = 69,
        posY = 334,
        width = 339,
        height = 60,
        text = "PLAYER SANCTUARIES"
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val handCards = Label(
        posX = 69,
        posY = 621,
        width = 339,
        height = 60,
        text = "PLAYER HANDCARDS"
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    init {
        playerInventoryOverlay.add(handCards)
        playerInventoryOverlay.add(playerStory)
        playerInventoryOverlay.add(playerSanctuaries)
    }


    /**
     * sanctuaryStackOverlay overlay and all its components that are hidden before bottom press.
     * @property sanctuaryStackEscape is used to leave the Overlay
     */
    private val sanctuaryStackOverlay = Pane<StaticComponentView<*>>(
        posX = 0,
        posY = 165,
        width = 1920,
        height = 915,
        visual = ColorVisual(Color(172, 172, 172, 220))
    ).apply {
        isVisible = false
    }

    private val sanctuaryStackEscape = Button(
        posX = 69,
        posY = 212,
        width = 339,
        height = 60,
        text = "SANCTUARIES",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    /**
     * The GridPane containing all sanctuary Cards.
     */
    private var sanctuaryGrid = GridPane<CardView>(
        posX = 70,
        posY = 274,
        rows = 0,
        columns = 0,
        spacing = 20,
        layoutFromCenter = true
    )

    init {
        sanctuaryStackOverlay.add(sanctuaryStackEscape)
        sanctuaryStackOverlay.add(sanctuaryGrid)
    }


    /**
     * drawStackOverlay overlay and all its components that are hidden before bottom press.
     * @property drawStackEscape is used to leave the Overlay
     */
    private val drawStackOverlay = Pane<StaticComponentView<*>>(
        posX = 0,
        posY = 165,
        width = 1920,
        height = 915,
        visual = ColorVisual(Color(172, 172, 172, 220))
    ).apply {
        isVisible = false
    }

    private val drawStackEscape = Button(
        posX = 69,
        posY = 212,
        width = 339,
        height = 60,
        text = "DRAWSTACK",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    /**
     * The GridPane containing all region Cards.
     */
    private var regionGrid = GridPane<CardView>(
        posX = 70,
        posY = 274,
        rows = 0,
        columns = 0,
        spacing = 20,
        layoutFromCenter = true
    )

    init {
        drawStackOverlay.add(drawStackEscape)
        sanctuaryStackOverlay.add(regionGrid)
    }










    private val playerSanctuaryArea = Label(
        posX = 14,
        posY = 392,
        width = 472,
        height = 355,
    ).apply {
        opacity = 0.35
        visual = ColorVisual(r = 172, g = 172, b = 172)
    }
    private val playerSanctuaryAreaText = Label(
        posX = 37,
        posY = 401,
        text = "PLAYER SANCTUARIES",
        font = Font(size = 16, color = Color(58, 33, 100))
    )

    private val selectableRegionCardsArea = Label(
        posX = 510,
        posY = 210,
        width = 911,
        height = 413,
    ).apply {
        opacity = 0.35
        visual = ColorVisual(r = 172, g = 172, b = 172)
    }
    private val selectableRegionCardsAreaText = Label(
        posX = 544,
        posY = 221,
        text = "SELECTABLE REGION CARDS",
        font = Font(size = 16, color = Color(58, 33, 100))
    )

    private val playerStoryArea = Label(
        posX = 544,
        posY = 641,
        width = 830,
        height = 142,
    ).apply {
        opacity = 0.35
        visual = ColorVisual(r = 172, g = 172, b = 172)
    }
    private val playerStoryAreaText = Label(
        posX = 573,
        posY = 645,
        text = "PLAYER STORY",
        font = Font(size = 16, color = Color(58, 33, 100))
    )

    private val handCardsArea = Label(
        posX = 544,
        posY = 795,
        width = 832,
        height = 251,
    ).apply {
        opacity = 0.35
        visual = ColorVisual(r = 172, g = 172, b = 172)
    }
    private val handCardsAreaText = Label(
        posX = 573,
        posY = 801,
        text = "PLAYER HANDCARDS",
        font = Font(size = 16, color = Color(58, 33, 100))
    )

    private val drawPilesArea = Label(
        posX = 1462,
        posY = 345,
        width = 407,
        height = 278,
    ).apply {
        opacity = 0.35
        visual = ColorVisual(r = 172, g = 172, b = 172)
    }
    private val drawPilesAreaText = Label(
        posX = 1477,
        posY = 357,
        text = "DRAW PILES",
        font = Font(size = 16, color = Color(58, 33, 100))
    )


    private val playCardButton = Button(
        posX = 1627,
        posY = 1002,
        width = 186,
        height = 65,
        text = "PLAY CARD",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val saveGameButton = Button(
        posX = 37,
        posY = 780,
        width = 240,
        height = 62,
        text = "SAVE GAME",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val undoButton = Button(
        posX = 37,
        posY = 857,
        width = 240,
        height = 62,
        text = "UNDO",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val redoButton = Button(
        posX = 37,
        posY = 935,
        width = 240,
        height = 62,
        text = "REDO",
        font = Font(size = 16, color = Color(58, 33, 62))
    ).apply {
        visual = ColorVisual(235, 92, 32)
    }

    private val titleFarAway = Label(
        posX = 1303,
        posY = 24,
        width = 527,
        height = 116
    )

    private val playerButton01 = Button(
        posX = 37,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar01_fill.png")
    }

    private val playerButton02 = Button(
        posX = 198,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar02_fill.png")
    }

    private val playerButton03 = Button(
        posX = 366,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar03_fill.png")
    }

    private val playerButton04 = Button(
        posX = 534,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar04_fill.png")
    }

    private val playerButton05 = Button(
        posX = 702,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar05_fill.png")
    }

    private val playerButton06 = Button(
        posX = 870,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        visual = ImageVisual("avatar/avatar05_fill.png") //Update Resources with 6th Avatar
    }

    /**
     * Function to highlight the selected Player and blur all others
     */
    private fun highlightSelectedPlayer(activeButton: Button) {
        playerButtons.forEach { it.opacity = 0.3 }

        activeButton.opacity = 1.0

    }

    private fun resetHighlight() {
        playerButtons.forEach { it.opacity = 1.0 }
    }

    private val playerButtons = listOf(
        playerButton01,
        playerButton02,
        playerButton03,
        playerButton04,
        playerButton05,
        playerButton06
    )




    init {
        opacity = 0.7

        addComponents(
            backGround,
            titleBanner,
            playerSanctuaryArea,
            playerSanctuaryAreaText,
            selectableRegionCardsArea,
            selectableRegionCardsAreaText,
            playerStoryArea,
            playerStoryAreaText,
            handCardsArea,
            handCardsAreaText,
            drawPilesArea,
            drawPilesAreaText,
            playCardButton,
            saveGameButton,
            undoButton,
            redoButton,
            titleFarAway,
            playerButton01,
            playerButton02,
            playerButton03,
            playerButton04,
            playerButton05,
            playerButton06,



            playerInventoryOverlay,
            drawStackOverlay,
            sanctuaryStackOverlay

        )

        loadFont("font/Rag-Regular.otf")

        /**
         * Used for Opening and Closing playerInventory
         */
        playerButtons.forEach { button ->
            button.onMouseClicked = {
                playerInventoryOverlay.isVisible = true
                highlightSelectedPlayer(button)
            }
        }

        playerInventoryOverlay.onMouseClicked = {
            playerInventoryOverlay.isVisible = false
            resetHighlight()
        }
    }
}