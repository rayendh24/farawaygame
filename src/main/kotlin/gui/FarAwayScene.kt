package gui

import entity.*
import gui.components.LabeledStackView
import service.*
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
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameApplication.Companion.loadFont
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ImageVisual
import tools.aqua.bgw.visual.Visual
import kotlin.math.roundToInt

/**
 * Contains the components and functions for our game scene
 * @property app a reference to [FarawayApplication]
 * @property rootService a reference to [RootService], allows
 * us to connect GUI and service layers
 */
class FarAwayScene(
    private val app: FarawayApplication,
    private val rootService: RootService
) : BoardGameScene(1920, 1080), Refreshable {


    private val imageLoader = CardImageLoader()

    private val selectedCards = mutableListOf<Card>()

    private var isBotMoveScheduled = false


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

    private val inventoryBackground = Label(
        posX = 0,
        posY = 165,
        width = 1920,
        height = 915,
        visual = ImageVisual("backgrounds/area.png")
    ).apply {
        opacity = 0.85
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
        posY = 0,
        width = 1920,
        height = 915,
        visual = ColorVisual.TRANSPARENT
    ).apply {
        isVisible = false
    }

    private val overlayStoryView = Pane<CardView>(
        posX = 70,
        posY = 285,
        width = 1470,
        height = 190,
        visual = ColorVisual.TRANSPARENT
    )

    private val overlaySanctuaryView = Pane<CardView>(
        posX = 70,
        posY = 562,
        width = 1170,
        height = 200,
        visual = ColorVisual.TRANSPARENT
    )

    private val overlayPlayerHandView = Pane<CardView>(
        posX = 70,
        posY = 845,
        width = 620,
        height = 190,
        visual = ColorVisual.TRANSPARENT
    )

    private val playerStoryText = Label(
        posX = 70,
        posY = 210,
        width = 339,
        height = 60,
        text = "PLAYER STORY",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png")
        isVisible = false
    }

    private val playerSanctuariesText = Label(
        posX = 70,
        posY = 486,
        width = 339,
        height = 60,
        text = "PLAYER SANCTUARIES",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png")
        isVisible = false
    }

    private val playerHandCardsText = Label(
        posX = 70,
        posY = 770,
        width = 339,
        height = 60,
        text = "PLAYER HANDCARDS",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png")
        isVisible = false
    }

    private val emptyRegionStack = CardView(
        width = 206,
        height = 206,
        front = ImageVisual("backgrounds/back.jpg").apply {
            style.borderRadius = BorderRadius.LARGE
        }
    ).apply {
        isDisabled = true
    }


    init {

        playerInventoryOverlay.add(inventoryBackground)
        playerInventoryOverlay.add(playerHandCardsText)
        playerInventoryOverlay.add(playerStoryText)
        playerInventoryOverlay.add(playerSanctuariesText)

        playerInventoryOverlay.add(overlayStoryView)
        playerInventoryOverlay.add(overlaySanctuaryView)
        playerInventoryOverlay.add(overlayPlayerHandView)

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
    private val sanctuaryGrid = GridPane<CardView>(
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
    private val regionGrid = GridPane<CardView>(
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


    private val playerSanctuaryArea = Pane<CardView>(
        posX = 22,
        posY = 267,
        width = 472,
        height = 355,
        visual = ColorVisual.TRANSPARENT
    )

    private val playerSanctuaryAreaBackground = Label(
        posX = 22,
        posY = 267,             // 210 + 412 = 622 622 - 355
        width = 472,
        height = 355,
        visual = ImageVisual("backgrounds/area.png").apply {
            style.borderRadius = BorderRadius.MEDIUM
        }
    ).apply {
        opacity = 0.25
    }


    private val playerSanctuaryAreaText = Label(
        posX = 24,
        posY = 276,
        width = 200,
        height = 18,
        text = "PLAYER SANCTUARIES",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    )


    private val selectableCardArea = Pane<CardView>(
        posX = 510,
        posY = 210,
        width = 911,
        height = 412,
        visual = ColorVisual.TRANSPARENT
    )

    private val selectableCardAreaBackground = Label(
        posX = 510,
        posY = 210,
        width = 911,
        height = 412,
        visual = ImageVisual("backgrounds/area.png").apply {
            style.borderRadius = BorderRadius.MEDIUM
        },
    ).apply {
        opacity = 0.25
    }

    private val selectableAreaText = Label(
        posX = 524,
        posY = 217,
        width = 300,
        height = 24,
        text = "",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        ),
        alignment = Alignment.CENTER_LEFT
    )

    private val playerStoryArea = Label(
        posX = 426,
        posY = 638,
        width = 1065,
        height = 142,
    ).apply {
        opacity = 0.25
        visual = ColorVisual(r = 172, g = 172, b = 172).apply {
            style.borderRadius = BorderRadius.MEDIUM
        }
    }
    private val playerStoryAreaText = Label(
        posX = 443,
        posY = 645,
        width = 300,
        text = "PLAYER STORY",
        alignment = Alignment.TOP_LEFT,
        font = Font(
            size = 14,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    )

    private val storyView = Pane<CardView>(
        posX = 427,
        posY = 641,
        width = 1065,
        height = 140,
    )


    private val handCardsArea = Label(
        posX = 544,
        posY = 795,
        width = 832,
        height = 251,
    ).apply {
        opacity = 0.25
        visual = ColorVisual(r = 172, g = 172, b = 172).apply {
            style.borderRadius = BorderRadius.MEDIUM
        }
    }
    private val handCardsAreaText = Label(
        posX = 495,
        posY = 798,
        width = 300,
        text = "PLAYER HANDCARDS",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    )

    private val drawPilesArea = Label(
        posX = 1437,
        posY = 344,
        width = 407,
        height = 278,
    ).apply {
        opacity = 0.25
        visual = ColorVisual(r = 172, g = 172, b = 172).apply {
            style.borderRadius = BorderRadius.MEDIUM
        }
    }
    private val drawPilesAreaText = Label(
        posX = 1438,
        posY = 350,
        text = "DRAW PILES",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    )


    private val actionButton = Button(
        posX = 1524,
        posY = 999,
        width = 186,
        height = 65,
        text = "",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {

        visual = ImageVisual("buttons/blankButton02.png")
        isDisabled = true

        onMouseClicked = {
            handleActionButton()
        }
    }


    private val saveGameButton = Button(
        posX = 37,
        posY = 780,
        width = 240,
        height = 62,
        text = "SAVE GAME",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png").apply {
            style.borderRadius = BorderRadius.SMALL
        }
        isVisible = true
        onMouseClicked = {
            rootService.playerActionService.saveGame()
        }
    }

    private val undoButton = Button(
        posX = 37,
        posY = 857,
        width = 240,
        height = 62,
        text = "UNDO",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png").apply {
            style.borderRadius = BorderRadius.SMALL
        }
        isVisible = true
        onMouseClicked = {
            rootService.playerActionService.undo()
        }
    }

    private val redoButton = Button(
        posX = 37,
        posY = 935,
        width = 240,
        height = 62,
        text = "REDO",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ImageVisual("buttons/blankButton02.png").apply {
            style.borderRadius = BorderRadius.SMALL
        }
        isVisible = true
        onMouseClicked = {
            rootService.playerActionService.redo()
        }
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
        isVisible = false
    }

    private val playerButton02 = Button(
        posX = 198,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        isVisible = false
    }

    private val playerButton03 = Button(
        posX = 366,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        isVisible = false
    }

    private val playerButton04 = Button(
        posX = 534,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        isVisible = false
    }

    private val playerButton05 = Button(
        posX = 702,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        isVisible = false
    }

    private val playerButton06 = Button(
        posX = 870,
        posY = 32,
        width = 123,
        height = 102
    ).apply {
        isVisible = false
    }

    private val playerNameText = List(6) {
        Label(
            width = 107,
            height = 27,
            font = Font(
                size = 14,
                color = Color(0xEB5C20),
                family = "Inter",
                fontWeight = Font.FontWeight.EXTRA_BOLD
            )
        ).apply {
            alignment = Alignment.CENTER
            isVisible = false
        }
    }

    private val sanctuaryStack = LabeledStackView(
        posX = 1471,
        posY = 464,
        width = 90,
        height = 138,
    )

    private val regionStack = LabeledStackView(
        posX = 1606,
        posY = 398,
        width = 206,
        height = 206,
    )


    private val playerButtons = listOf(
        playerButton01,
        playerButton02,
        playerButton03,
        playerButton04,
        playerButton05,
        playerButton06
    )

    private val handCardsView = Pane<CardView>(
        posX = 576,
        posY = 826,
        width = 760,
        height = 206,
    )


    private var simulationSpeed = 1.0

    private var performBotMoveOnUnpause = false

    private val delayMultiplier get() = 1 / kotlin.math.max(simulationSpeed, 1.0)

    private val endTurnDelay get() = (2000 * delayMultiplier).roundToInt()


    private val playButton = Button(
        posX = 1725,
        posY = 1009,
        width = 45,
        height = 45,
        visual = ImageVisual("buttons/color_play_button.png")
    ).apply {
        isDisabled = false
        isVisible = true
        onMouseClicked = {
            setSpeed(1.0)
        }
    }

    private val pauseButton = Button(
        posX = 1785,
        posY = 1009,
        width = 45,
        height = 45,
        visual = ImageVisual("buttons/color_pause_button.png")
    ).apply {
        isDisabled = false
        isVisible = true
        onMouseClicked = {
            setSpeed(0.0)
        }
    }

    private val speedButton = Button(
        posX = 1845,
        posY = 1005,
        width = 54,
        height = 54,
        visual = ImageVisual("buttons/color_speed_button.png")
    ).apply {
        isDisabled = false
        isVisible = true
        onMouseClicked = {
            setSpeed(2.0)
        }
    }

    init {
        opacity = 0.7

        addComponents(
            backGround,
            titleBanner,
            playerSanctuaryAreaBackground,
            playerSanctuaryAreaText,
            playerSanctuaryArea,
            selectableCardAreaBackground,
            selectableCardArea,
            selectableAreaText,
            playerStoryArea,
            playerStoryAreaText,
            handCardsArea,
            handCardsAreaText,
            drawPilesArea,
            drawPilesAreaText,
            actionButton,
            playButton,
            pauseButton,
            speedButton,
            saveGameButton,
            undoButton,
            redoButton,
            titleFarAway,


            handCardsView,
            storyView,
            sanctuaryStack,
            regionStack,

            playerInventoryOverlay,

            *playerNameText.toTypedArray(),

            playerButton01,
            playerButton02,
            playerButton03,
            playerButton04,
            playerButton05,
            playerButton06,

            drawStackOverlay,
            sanctuaryStackOverlay

        )

        loadFont("font/Rag-Regular.otf")

        /**
         * Used for Opening and Closing playerInventory
         */

        playerButtons.forEachIndexed { index, button ->
            try {
                button.visual = ImageVisual("avatar/${index + 1}.png")
            } catch (e: IllegalArgumentException) {
                e.printStackTrace()
                button.visual = ColorVisual.RED
            }
            button.onMouseClicked = {
                val game = checkNotNull(rootService.currentGame)
                val state = checkNotNull(game.currentState)
                val currentPlayerIndex = state.currentPlayer % state.players.size

                if (index < state.players.size) {

                    val clickedPlayer = state.players[index]

                    val isClickable = if (game.isOnlineGame) {
                        clickedPlayer.type == PlayerType.REMOTE
                    } else {
                        index != currentPlayerIndex
                    }

                    if (isClickable) {

                        val selectedPlayer = state.players[index]
                        playerInventoryOverlay.isVisible = true
                        playerStoryText.isVisible = true
                        playerSanctuariesText.isVisible = true
                        playerHandCardsText.isVisible = true
                        highlightSelectedPlayer(button)

                        val visibleCardsInView = getVisiblePlayedCard(selectedPlayer, state)

                        fillAreaWithCards(
                            overlayStoryView,
                            visibleCardsInView,
                            186,
                            186,
                            27,
                            0,
                            0,
                            0,
                            8
                        ) { _, _ ->
                        }

                        fillAreaWithCards(
                            overlaySanctuaryView,
                            selectedPlayer.playedSanctuaryCards,
                            125,
                            192,
                            27,
                            0,
                            0,
                            0,
                            8
                        ) { _, _ ->
                        }

                        val advanceModeCards = if (state.phase == Phase.SELECT_STARTING_HAND) {
                            emptyList()
                        } else {
                            getVisibleHandCards(selectedPlayer, state)
                        }


                        fillAreaWithCards(
                            overlayPlayerHandView,
                            advanceModeCards,
                            186,
                            186,
                            27,
                            0,
                            0,
                            0,
                            3
                        ) { _, _ ->
                        }
                    }
                }
            }
        }

        playerInventoryOverlay.onMouseClicked = {
            playerInventoryOverlay.isVisible = false
            playerStoryText.isVisible = false
            playerSanctuariesText.isVisible = false
            playerHandCardsText.isVisible = false

            updatePlayerHighlight()
        }
        sanctuaryStack.onMouseClicked = {
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)

            openStackOverlay(
                title = "SANCTUARY DRAW STACK",
                cards = state.drawPileSanctuary,
                cardWidth = 115,
                cardHeight = 176,
                maxPerRow = 12
            )
        }
        regionStack.onMouseClicked = {
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)

            openStackOverlay(
                title = "REGION DRAW STACK",
                cards = state.drawPileRegion,
                cardWidth = 120,
                cardHeight = 120,
                maxPerRow = 12
            )
        }


    }

    /**
     * Function to highlight the selected Player and blur all others
     */
    private fun highlightSelectedPlayer(activeButton: Button) {
        playerButtons.forEach { it.opacity = 0.3 }

        activeButton.opacity = 1.0

    }

    private fun performNextMove() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (currentPlayer.type == PlayerType.BOT) {
            // just having one bot move scheduled
            if (isBotMoveScheduled) return

            if (simulationSpeed == 0.0) {
                performBotMoveOnUnpause = true
                actionButton.text = "PAUSE"
                actionButton.isDisabled = true
                return
            }

            performBotMoveOnUnpause = false

            actionButton.isDisabled = false
            actionButton.text = "BOT MOVE"

            isBotMoveScheduled = true

            val delay = tools.aqua.bgw.animation.DelayAnimation(duration = endTurnDelay).apply {
                onFinished = {
                    isBotMoveScheduled = false
                    if (simulationSpeed > 0.0) {
                        rootService.botService.processBotAction()
                    } else {
                        performBotMoveOnUnpause = true
                    }
                }
            }

            playAnimation(delay)

        }
    }

    private fun setSpeed(speedValues: Double) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        simulationSpeed = speedValues

        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (currentPlayer.type == PlayerType.BOT) {
            if (simulationSpeed == 0.0) {
                actionButton.text = "PAUSED (BOT TURN)"
                actionButton.isDisabled = true
            } else {
                actionButton.text = "BOT MOVE"
            }
        }

        if (simulationSpeed > 0.0 && performBotMoveOnUnpause) {
            performBotMoveOnUnpause = false
            performNextMove()
        }

    }


    private fun openStackOverlay(
        title: String,
        cards: List<Card>,
        cardWidth: Int,
        cardHeight: Int,
        maxPerRow: Int
    ) {
        playerInventoryOverlay.isVisible = true

        playerStoryText.isVisible = false
        playerSanctuariesText.isVisible = false
        playerHandCardsText.isVisible = false

        playerStoryText.text = title
        playerStoryText.isVisible = true

        overlayStoryView.clear()
        overlaySanctuaryView.clear()
        overlayPlayerHandView.clear()

        fillAreaWithCards(
            areaPane = overlayStoryView,
            cards = cards,
            cardWidth = cardWidth,
            cardHeight = cardHeight,
            gapX = 27,
            gapY = 27,
            startX = 0,
            startY = 0,
            maxPerRow = maxPerRow
        ) { _, cardView ->
            cardView.isDisabled = true
            cardView.opacity = 1.0
        }
    }


    /**
     * Representation of our Faraways cards in UI
     * @property card our [Card] object, whether a
     * [RegionCard] or a [SanctuaryCard]
     * @param front the [Visual] of the card located in resources
     */
    class FarawayCardView(
        val card: Card,
        front: Visual
    ) : CardView(front = front)


    private fun <T : Card> fillAreaWithCards(
        areaPane: Pane<CardView>,
        cards: List<T>,
        cardWidth: Number,
        cardHeight: Number,
        gapX: Number,
        gapY: Number,
        startX: Number,
        startY: Number,
        maxPerRow: Int,
        enableZoom: Boolean = false,
        onCardClicked: (T, FarawayCardView) -> Unit
    ) {

        areaPane.clear()

        cards.forEachIndexed { index, card ->

            val col = index % maxPerRow
            val row = index / maxPerRow

            val posX = startX.toDouble() + col * (cardWidth.toDouble() + gapX.toDouble())

            val posY = startY.toDouble() + row * (cardHeight.toDouble() + gapY.toDouble())


            val frontVisual = imageLoader.frontImage(card)

            val cardView = FarawayCardView(
                card = card,
                front = frontVisual
            ).apply {

                width = cardWidth.toDouble()
                height = cardHeight.toDouble()
                this.posX = posX
                this.posY = posY


            }
            cardView.onMouseClicked = {
                onCardClicked(card, cardView)
            }

            if (enableZoom) {
                cardView.onMouseEntered = {
                    cardView.scale = 1.5
                    cardView.toFront()
                }

                cardView.onMouseExited = {

                    val isSelected = selectedCards.any { it.id == card.id }

                    if (isSelected) {
                        cardView.scale = 1.05
                    } else {
                        cardView.scale = 1.0
                    }


                }
            }

            areaPane.add(cardView)
        }
    }


    private fun getLocalBotPlayer(state: GameState): Player {
        val game = checkNotNull(rootService.currentGame)
        if (game.isOnlineGame) {
            for (player in state.players) {
                if (player.type == PlayerType.LOCAL) {
                    return player
                }
                if (player.type == PlayerType.BOT) {
                    return player
                }
            }
        }

        return state.players[state.currentPlayer % state.players.size]
    }


    private fun getVisiblePlayedCard(player: Player, state: GameState): List<RegionCard> {
        val playedCard = player.playedRegionCards

        if (state.phase == Phase.PLAY_HAND_CARD && playedCard.size == state.currentRound) {
            return playedCard.dropLast(1)
        }

        return playedCard
    }

    private fun getVisibleHandCards(player: Player, state: GameState): List<RegionCard> {
        val currentHand = player.hand.toMutableList()

        if (state.phase == Phase.PLAY_HAND_CARD && player.playedRegionCards.size == state.currentRound) {
            val hiddenCard = player.playedRegionCards.last()
            currentHand.add(hiddenCard)
        }

        return currentHand
    }

    private fun showRegionArea(cards: List<RegionCard>) {
        selectableAreaText.text = "PHASE: SELECT REGION CARD"

        fillAreaWithCards(
            areaPane = selectableCardArea,
            cards = cards,
            cardWidth = 165,
            cardHeight = 166,
            gapX = 54,
            gapY = 17,
            startX = 37,
            startY = 41,
            maxPerRow = 4
        ) { clickedCard, clickedView ->
            handleSelectedCards(clickedCard, clickedView)
        }
    }

    private fun showSanctuaryArea(cards: List<SanctuaryCard>) {
        selectableAreaText.text = "PHASE: SELECT SANCTUARY CARD"

        fillAreaWithCards(
            areaPane = selectableCardArea,
            cards = cards,
            cardWidth = 111,
            cardHeight = 158,
            gapX = 18,
            gapY = 16,
            startX = 13,
            startY = 39,
            maxPerRow = 7
        ) { clickedCard, cardView ->

            handleSelectedCards(clickedCard, cardView)
        }
    }

    private fun updateMiddleSection() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (currentPlayer.selectableSanctuaryCards.isNotEmpty()) {
            updateSanctuaryStackView(state.drawPileSanctuary, sanctuaryStack)
            showSanctuaryArea(currentPlayer.selectableSanctuaryCards)
            return
        }

        when (state.phase) {
            Phase.SELECT_CARDS -> {
                if (state.currentRound >= 8) {
                    if (!game.isOnlineGame && state.players[state.currentPlayer].type != PlayerType.BOT) {
                        rootService.playerActionService.selectRegionCard(null)
                    }
                    return
                }
                showRegionArea(state.availableRegionCards)
            }

            Phase.SELECT_STARTING_HAND -> {
                showRegionArea(currentPlayer.hand)
            }

            Phase.PLAY_HAND_CARD -> {
                if (state.currentRound > 8) return
                showRegionArea(state.availableRegionCards)
                selectableAreaText.text = "PHASE: PLAY HAND CARD"
            }
        }
    }

    private fun showPlayerSanctuaryArea(cards: List<SanctuaryCard>) {
        fillAreaWithCards(
            areaPane = playerSanctuaryArea,
            cards = cards,
            cardWidth = 90,
            cardHeight = 138,
            gapX = 27,
            gapY = 10,
            startX = 15,
            startY = 48,
            maxPerRow = 4
        ) { _, cardView ->

            cardView.isDisabled = true
            cardView.opacity = 1.0
        }
    }

    private fun handleActionButton() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (simulationSpeed == 0.0) {
            setSpeed(1.0)
        }

        if (selectedCards.isNotEmpty()) {

            when (phase) {

                Phase.SELECT_CARDS -> {
                    val selectedCard = selectedCards.first()

                    if (selectedCard is RegionCard) {
                        rootService.playerActionService.selectRegionCard((selectedCard))
                    } else {
                        if (selectedCard is SanctuaryCard) {
                            rootService.playerActionService.selectSanctuaryCard((selectedCard))
                        }
                    }

                }

                Phase.PLAY_HAND_CARD -> {
                    val card = selectedCards.first()
                    if (card is RegionCard) {
                        rootService.playerActionService.playRegionCard(card)
                    }
                }

                Phase.SELECT_STARTING_HAND -> {
                    val regionCards = selectedCards.filterIsInstance<RegionCard>()

                    if (regionCards.size == 3) {
                        rootService.playerActionService.selectStartHand(regionCards, currentPlayer)
                    }
                }
            }

            selectedCards.clear()
            actionButton.isDisabled = true

            selectableCardArea.components.forEach {
                it.opacity = 1.0
                it.scale = 1.0
            }
        }
    }

    private fun isClickable(card: FarawayCardView): Boolean {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (currentPlayer.type != PlayerType.LOCAL) {
            return false
        }

        if (phase == Phase.SELECT_STARTING_HAND) {
            return card.parent == selectableCardArea
        }

        if (phase == Phase.SELECT_CARDS) {
            return card.parent == selectableCardArea
        }
        if (phase == Phase.PLAY_HAND_CARD) {
            return card.parent == handCardsView
        }
        return false
    }

    private fun handleSelectedCards(clickedCard: Card, clickedView: FarawayCardView) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase


        if (!isClickable(clickedView)) return

        val isSelected = selectedCards.any { it.id == clickedCard.id }

        when (phase) {
            Phase.SELECT_STARTING_HAND -> {
                if (isSelected) {
                    selectedCards.remove(clickedCard)
                } else {
                    if (selectedCards.size < 3) {
                        selectedCards.add(clickedCard)
                    }
                }
                actionButton.isDisabled = (selectedCards.size != 3)
            }

            else -> {
                if (isSelected) {
                    selectedCards.remove(clickedCard)
                } else {
                    selectedCards.clear()
                    selectedCards.add(clickedCard)

                }
                actionButton.isDisabled = selectedCards.isEmpty()
            }
        }

        updateSelection()


    }

    private fun updateSelection() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase

        val views = when (phase) {
            Phase.SELECT_STARTING_HAND, Phase.SELECT_CARDS ->
                selectableCardArea.components

            Phase.PLAY_HAND_CARD ->
                handCardsView.components
        }.filterIsInstance<FarawayCardView>()

        views.forEach { view ->
            val selected = selectedCards.any { it.id == view.card.id }
            view.opacity = 1.0
            view.scale = if (selected) 1.05 else 1.0
        }
    }


    private fun updateButtons() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase

        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        if (currentPlayer.type != PlayerType.LOCAL) {
            actionButton.isDisabled = true
            actionButton.text = if (currentPlayer.type == PlayerType.BOT) "BOT MOVE" else "WAITING"

        } else {
            actionButton.text = when (phase) {
                Phase.PLAY_HAND_CARD -> "PLAY CARD"
                Phase.SELECT_STARTING_HAND -> "TAKE CARDS"
                else -> "SELECT"
            }
        }

        actionButton.isDisabled =
            state.players[state.currentPlayer % state.players.size].type != PlayerType.LOCAL

        val activeBots = state.players.sumOf { player ->
            player.botDifficulty ?: 0
        }

        if (activeBots > 0) {
            pauseButton.isVisible = true
            playButton.isVisible = true
            speedButton.isVisible = true

            val isBotTurn = currentPlayer.type == PlayerType.BOT

            pauseButton.isDisabled = !isBotTurn
            playButton.isDisabled = !isBotTurn
            speedButton.isDisabled = !isBotTurn

        } else {
            pauseButton.isVisible = false
            playButton.isVisible = false
            speedButton.isVisible = false
        }


    }

    private fun updateHandcards() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val currentPlayer = getLocalBotPlayer(state)

        fillAreaWithCards(
            handCardsView,
            currentPlayer.hand,
            cardWidth = 205,
            cardHeight = 205,
            gapX = 71,
            gapY = 0,
            startX = 3,
            startY = 0,
            maxPerRow = 3
        ) { clickedCard, clickedView ->
            handleSelectedCards(clickedCard, clickedView)
        }
    }

    private fun updateStory() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val currentPlayer = getLocalBotPlayer(state)

        fillAreaWithCards(
            storyView,
            currentPlayer.playedRegionCards,
            cardWidth = 105,
            cardHeight = 105,
            gapX = 24,
            gapY = 17,
            startX = 29,
            startY = 25,
            enableZoom = true,
            maxPerRow = 8
        ) { clickedCard, clickedView ->
            handleSelectedCards(clickedCard, clickedView)
        }
    }


    private fun updatePlayerHead() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val players = state.players

        playerButtons.forEach { it.isVisible = false }
        playerNameText.forEach { it.isVisible = false }

        val startX = 37.0
        val gapX = 171.0

        val sortedNames = players.map { it.name.trim() }.sorted()

        players.forEachIndexed { index, player ->
            if (index < playerButtons.size) {
                val button = playerButtons[index]
                val label = playerNameText[index]

                button.posX = startX + (index * gapX)

                label.posX = button.posX + 10
                label.posY = button.posY + 105

                label.text = player.name

                if (game.isOnlineGame && (player.type == PlayerType.LOCAL || player.type == PlayerType.BOT)) {
                    label.text = "YOU"
                } else {
                    label.text = player.name
                }

                val avatarIndex = sortedNames.indexOf(player.name.trim()) + 1

                try {
                    val safeIndex = if (avatarIndex > 0) avatarIndex else 1
                    button.visual = ImageVisual("avatar/${safeIndex}.png")
                } catch (e: IllegalArgumentException) {
                    e.printStackTrace()
                    button.visual = ColorVisual.RED
                }

                button.isVisible = true
                label.isVisible = true

            }
        }
        updatePlayerHighlight()
    }

    private fun updatePlayerHighlight() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val currentPlayerIndex = state.currentPlayer % state.players.size

        playerButtons.forEachIndexed { index, button ->
            if (button.isVisible) {
                if (index == currentPlayerIndex) {
                    button.opacity = 1.0
                    button.scale = 1.1
                } else {
                    button.opacity = 0.5
                    button.scale = 1.0
                }
            }
        }
    }

    private fun updateSanctuaryStackView(
        cardList: MutableList<SanctuaryCard>,
        stackView: LabeledStackView,
    ) {

        val sanctuaryWidth = 90.0
        val sanctuaryHeight = 138.0

        stackView.clear()

        cardList.reversed().forEach { card ->

            val frontVisual = imageLoader.frontImage(card)

            val cardView = FarawayCardView(
                card = card,
                front = frontVisual
            ).apply {
                width = sanctuaryWidth
                height = sanctuaryHeight
            }

            stackView.add(cardView)
        }
    }

    private fun updateRegionStackView(
        cardList: MutableList<RegionCard>,
        stackView: LabeledStackView,
    ) {
        stackView.clear()

        if (cardList.isEmpty()) {
            stackView.add(emptyRegionStack)
        }

        val regionSize = 206.0


        cardList.reversed().forEach { card ->
            val frontVisual = imageLoader.frontImage(card)
            val cardView = FarawayCardView(
                card = card,
                front = frontVisual
            ).apply {
                width = regionSize
                height = regionSize
            }

            stackView.add(cardView)
        }
    }

    private fun isMyTurn(): Boolean {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val currentPlayer = state.players[state.currentPlayer % state.players.size]
        return currentPlayer.type == PlayerType.LOCAL || currentPlayer.type == PlayerType.BOT
    }


    override fun refreshAfterStartGame() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        updatePlayerHead()

        updateSanctuaryStackView(state.drawPileSanctuary, sanctuaryStack)
        updateRegionStackView(state.drawPileRegion, regionStack)

        updateMiddleSection()

        if (!app.advancedMode) {
            updateHandcards()
        }

        if (game.isOnlineGame) {
            saveGameButton.isVisible = false
            //loadGameButton.isVisible = false
            undoButton.isVisible = false
            redoButton.isVisible = false
        } else {
            saveGameButton.isVisible = true
            //loadGameButton.isVisible = true
            undoButton.isVisible = true
            redoButton.isVisible = true
        }

        updateButtons()

        performNextMove()
    }

    /**
     * Refreshes the GUI components after a player
     * end their turn
     */
    override fun refreshAfterEndTurn() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        selectedCards.clear()

        if (isMyTurn()) {
            if (state.phase != Phase.SELECT_STARTING_HAND) {
                updateHandcards()
            } else {
                handCardsView.clear()
            }
            updateMiddleSection()
            actionButton.isDisabled = false
        } else {
            if (game.isOnlineGame && state.phase != Phase.SELECT_STARTING_HAND) {
                updateHandcards()
            } else {
                handCardsView.clear()
            }

            updateMiddleSection()

            selectableAreaText.text = "WAITING FOR OTHER PLAYERS"
            actionButton.isDisabled = true
        }

        updateStory()

        val viewingPlayer = getLocalBotPlayer(state)

        showPlayerSanctuaryArea(viewingPlayer.playedSanctuaryCards)

        updateButtons()

        updatePlayerHead()

        performNextMove()
    }

    /**
     * Refreshes the GUI components after the game
     * changes into the next phase
     * @param phase the [Phase] that determines which components will be refreshed
     */
    override fun refreshAfterEndPhase(phase: Phase) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        when (phase) {

            // Happens during SELECT_STARTING_HAND -> PLAY_HAND_CARD phase change
            Phase.PLAY_HAND_CARD -> {


                // Make sure middle is cleared
                updateMiddleSection()

                selectedCards.clear()

                updatePlayerHead()

                // Update current players hand
                updateHandcards()

                updateButtons()

                updatePlayerHighlight()

                actionButton.isDisabled = true
            }


            // Happens during PLAY_HAND_CARD -> SELECT_CARDS phase change
            Phase.SELECT_CARDS -> {

                // Make sure no selections exist
                selectedCards.clear()

                updateStory()

                updateMiddleSection()

                updateButtons()
                actionButton.isDisabled = true
                updateRegionStackView(state.drawPileRegion, regionStack)

                updatePlayerHead()
            }

            else -> {
                // no UI change needed currently
            }
        }

        performNextMove()
    }

    private fun loadCompleteUI() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        // val currentPlayer = state.players[state.currentPlayer % state.players.size]

        selectedCards.clear()
        actionButton.isDisabled = true

        updateSanctuaryStackView(state.drawPileSanctuary, sanctuaryStack)
        updateRegionStackView(state.drawPileRegion, regionStack)

        updateMiddleSection()
        updatePlayerHead()

        updateStory()

        val viewingPlayer = getLocalBotPlayer(state)

        showPlayerSanctuaryArea(viewingPlayer.playedSanctuaryCards)

        if (state.phase != Phase.SELECT_STARTING_HAND) {
            updateHandcards()
        } else {
            handCardsView.clear()
        }

        if (game.isOnlineGame) {
            saveGameButton.isVisible = false
            //loadGameButton.isVisible = false
            undoButton.isVisible = false
            redoButton.isVisible = false
        } else {
            saveGameButton.isVisible = true
            //loadGameButton.isVisible = true
            undoButton.isVisible = true
            redoButton.isVisible = true
        }

        updateButtons()


    }


    /**
     * Refreshes the GUI components after a player selects a [RegionCard]
     * @param regionCard the [RegionCard] player selects
     */
    override fun refreshAfterSelectRegionCard(regionCard: RegionCard) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val phase = state.phase
        val currentPlayer =
            state.players[state.currentPlayer % state.players.size]

        if (phase == Phase.SELECT_CARDS) {
            val cardView = selectableCardArea.components
                .filterIsInstance<FarawayCardView>()
                .find { it.card.id == regionCard.id }

            cardView?.apply {
                opacity = 0.3
                scale = 1.0
                isDisabled = true
            }

            val selectedInArea = selectedCards.find { it.id == regionCard.id }

            if (selectedInArea != null) {
                selectedCards.remove(selectedInArea)

                if (selectedCards.isEmpty()) {
                    actionButton.isDisabled = true
                }
            }
            updateSanctuaryStackView(state.drawPileSanctuary, sanctuaryStack)
        }

        if (phase == Phase.SELECT_STARTING_HAND) {
            showRegionArea(currentPlayer.hand)
        }
    }

    /**
     * Refreshes the GUI components after a player selects a [SanctuaryCard]
     * @param sanctuaryCard the [SanctuaryCard] player selects
     */
    override fun refreshAfterSelectSanctuaryCard(sanctuaryCard: SanctuaryCard) {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)


        selectedCards.clear()
        actionButton.isDisabled = true
        updateButtons()

        val viewingPlayer = getLocalBotPlayer(state)

        showPlayerSanctuaryArea(viewingPlayer.playedSanctuaryCards)

        updateSanctuaryStackView(state.drawPileSanctuary, sanctuaryStack)

        updateMiddleSection()

        if (rootService.currentGame != null) performNextMove()

    }


    /**
     * Refreshes the GUI components after the action is undone
     */
    override fun refreshAfterUndo() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        simulationSpeed = 0.0
        loadCompleteUI()

        val currentPlayer =
            state.players[state.currentPlayer % state.players.size]
        if (currentPlayer.type == PlayerType.BOT) {
            performBotMoveOnUnpause = true
            actionButton.isDisabled = true
            actionButton.text = "PAUSED (BOT TURN)"
        }


    }

    /**
     * Refreshes the GUI components after the action is redone
     */
    override fun refreshAfterRedo() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        simulationSpeed = 0.0
        loadCompleteUI()

        val currentPlayer =
            state.players[state.currentPlayer % state.players.size]
        if (currentPlayer.type == PlayerType.BOT) {
            performBotMoveOnUnpause = true
            actionButton.isDisabled = true
            actionButton.text = "PAUSED (BOT TURN)"
        }
    }

    /**
     * Refreshes the GUI components after a local game is loaded
     */
    override fun refreshAfterLoadGame() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        simulationSpeed = 0.0
        loadCompleteUI()

        val currentPlayer =
            state.players[state.currentPlayer % state.players.size]
        if (currentPlayer.type == PlayerType.BOT) {
            performBotMoveOnUnpause = true
            actionButton.isDisabled = true
            actionButton.text = "PAUSED (BOT TURN)"
        }
    }
}
