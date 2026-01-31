package gui

import gui.components.*
import gui.types.*
import entity.*
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.StaticComponentView
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.style.BorderRadius
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * Represents an example scene with a greeting label.
 * This scene has a default size of 1920x1080 pixels and a green background.
 */
class LobbyScene(
    private val app: FarawayApplication,
    private val root: RootService
) : MenuScene(), Refreshable {

    /**
     * A temporary data holder representing the configuration of a single player.
     *
     * @property name The display name of the player or bot.
     * @property type The [PlayerType] (e.g., LOCAL, REMOTE, or BOT).
     * @property botDifficulty The difficulty level of the bot (nullable).
     */
    data class PlayerConfig(
        val name: String,
        val type: PlayerType,
        val botDifficulty: Int?
    )

    private var randomPlayerOrder = false

    private var selectedPlayer1: Int? = null
    private var selectedPlayer2: Int? = null


    /**
     * Currently selected player types.
     */
    val playerNames = mutableListOf<String>()

    val playerTypes = mutableListOf<PlayerType>()

    val botDifficulties = mutableListOf<Int?>()

    val playerCount get() = playerTypes.size

    /** Whether this is a hosted game with online players or a fully local game. */
    private var lobbyMode = LobbyMode.LOCAL

    val networkMode
        get() = lobbyMode != LobbyMode.LOCAL

    /** If [lobbyMode] is [LobbyMode.HOST] or [LobbyMode.GUEST], this is the index of the local player for this app. */
    private var localPlayerIndex: Int? = null


    private val mainBackground = Label(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080,
        visual = ImageVisual("backgrounds/main_background.png")
    )

    private val startGameButton = Button(
        width = 220,
        height = 60,
        posX = 850,
        posY = 690,
        text = "Start Game",
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            style.borderRadius = BorderRadius.MEDIUM
        },
    ).apply {
        onMouseClicked = {
            tryStartGame()
            app.playSound(app.clickSfx)
        }
    }

    private val advancedButton = Button(
        width = 115,
        height = 45,
        posX = 1085,
        posY = 705,
        text = "Advanced",
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            transparency = 0.8
            style.borderRadius = BorderRadius.MEDIUM
        },
    ).apply {
        onMouseClicked = {
            app.advancedMode = !app.advancedMode
            updateAdvButton()
        }
    }

    private val randomOrder = Button(
        width = 115,
        height = 45,
        posX = 720,
        posY = 705,
        text = "Random order",
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            transparency = 0.8
            style.borderRadius = BorderRadius.MEDIUM
        },
    ).apply {
        onMouseClicked = {
            randomPlayerOrder = !randomPlayerOrder
            updateRndButton()
        }
    }


    private val paneWidth = 40 * 4 + 10 + 6 * 200
    private val paneHeight = 260

    private val contentPane = Pane<StaticComponentView<*>>(
        posX = 1920 / 2 - paneWidth / 2,
        posY = 770,
        width = paneWidth,
        height = paneHeight,
        visual = ColorVisual(
            color = Color(0x3A213E)
        ).apply {
            style.borderRadius = BorderRadius.LARGE
        }
    )

    val lobbyCode = Label(
        posX = 1920 / 2 - 150,
        posY = 1040,
        width = 300,
        height = 30,
        text = "Lobby Code: ERROR",
        alignment = Alignment.CENTER,
        visual = ColorVisual(
            color = Color(0xEB5C20)
        ).apply {
            style.borderRadius = BorderRadius.MEDIUM
        }
    ).apply {
        isVisible = false

    }

    val playerSetupViews = List(6) { index ->
        val spacing = 30
        val width = 200
        val height = 240
        val distance = width + spacing
        PlayerSetupView(
            posX = 10 + distance * index,
            posY = 10,
            width = width,
            height = height,
            playerId = index,
            app = app
        ).apply {


            pawn.onMouseClicked = {
                handlePlayerSwapClick(index)
                if (selectedPlayer1 != null && selectedPlayer2 != null) {
                    val player1 = checkNotNull(selectedPlayer1)
                    val player2 = checkNotNull(selectedPlayer2)
                    swapPlayers(player1, player2)
                }
                updatePlayerSetupViews()
            }

            addButton.onMouseClicked = {
                if (playerCount < 6) {
                    addPlayer()
                    updatePlayerSetupViews()
                    app.playSound(app.clickSfx)
                }
            }

            removeButton.onMouseClicked = {
                val minPlayerLimit = if (networkMode) 0 else 1

                if (playerCount > minPlayerLimit) {
                    removePlayer()
                    updatePlayerSetupViews()
                    resetToDefault()
                    app.playSound(app.clickSfx)
                }
            }
        }
    }



    /**
     * Initializes the scene by setting the background color and adding the label.
     */
    init {
        updatePlayerSetupViews()
        for (view in playerSetupViews) {
            if (networkMode && view.playerId != 1) {
                view.difficultyButton.isVisible = false
            }
            view.onChanged = { id ->
                if (id < playerNames.size) {
                    val v = playerSetupViews[id]
                    playerNames[id] = if (v.state == 0 || networkMode) v.nameField.text.trim()
                    else v.botName.text.trim()

                    botDifficulties[id] = v.state
                    if (botDifficulties[id] != 0) {
                        playerTypes[id] = PlayerType.BOT
                        if (networkMode && id == localPlayerIndex) {
                            val client = checkNotNull(app.rootService.networkService.currentClient)
                            client.botDifficulty = botDifficulties[id]
                        }
                    } else {
                        if(networkMode && id != localPlayerIndex){
                            playerTypes[id] = PlayerType.REMOTE
                        }else {
                            playerTypes[id] = PlayerType.LOCAL
                        }
                        if (networkMode && id == localPlayerIndex) {
                            val client = checkNotNull(app.rootService.networkService.currentClient)
                            client.botDifficulty = null
                        }
                    }
                }
            }
        }

        addComponents(
            mainBackground,
            contentPane,
            randomOrder,
            startGameButton,
            advancedButton,
            lobbyCode,
        )

        addPlayer()
        addPlayer()
        contentPane.addAll(playerSetupViews)

        updateAdvButton()
        updateRndButton()
    }

    private fun handlePlayerSwapClick(index: Int) {
        if (selectedPlayer1 == null) {
            selectedPlayer1 = index
        } else if (selectedPlayer1 == index) {
            selectedPlayer1 = null
        } else if (selectedPlayer2 == null) {
            selectedPlayer2 = index
        } else if (selectedPlayer2 == index) {
            selectedPlayer1 = null
        }
        updatePlayerSetupViews()
    }

    private fun updateAdvButton() {
        if (app.advancedMode) {
            advancedButton.opacity = 1.0
        } else {
            advancedButton.opacity = 0.5
        }
    }

    private fun updateRndButton() {
        if (randomPlayerOrder) {
            randomOrder.opacity = 1.0
        } else {
            randomOrder.opacity = 0.5
        }
    }

    /**
     * Adds a player in the next free slot.
     *
     * @throws IllegalStateException if there were already 4 players present.
     */
    fun addPlayer() {
        check(playerCount < 6) { "Tried to add a seventh player." }

        val index = playerTypes.size

        if (index > 0){
            playerSetupViews[index].difficultyButton.isVisible = false
        }
        val playerType = if (!networkMode || localPlayerIndex == index) {
            PlayerType.LOCAL
        } else {
            PlayerType.REMOTE
        }

        var playerName = ""

        if (networkMode) {
            val client = checkNotNull(root.networkService.currentClient)
            playerName = client.joinedPlayers[index]
        } else {
            playerName = playerSetupViews[index].nameField.text.trim()
        }

        // don't change the name to bot # 1 easy in network game
        if (!networkMode) {
            val botName = playerSetupViews[index].botName.text.trim()
            playerTypes.add(playerType)
            if (playerSetupViews[index].state == 0) {
                playerNames.add(playerName)
            } else {
                playerNames.add(botName)
            }
        } else {
            playerTypes.add(playerType)
            playerNames.add(playerName)
        }

        botDifficulties.add(playerSetupViews[index].state)

        updatePlayerSetupViews()
    }

    /**
     * Removes the right-most player.
     *
     * @throws IllegalStateException if there was only 1 player (1 player is the minimum).
     */
    fun removePlayer() {
        playerTypes.removeLast()
        botDifficulties.removeLast()
        playerNames.removeLast()
        if (playerCount > 0) {
            updatePlayerSetupViews()
        }
    }

    private fun swapPlayers(playerIndex1: Int, playerIndex2: Int) {
        val name1 = playerNames[playerIndex1]
        val type1 = playerTypes[playerIndex1]
        val botDifficulty1 = botDifficulties[playerIndex1]

        val name2 = playerNames[playerIndex2]
        val type2 = playerTypes[playerIndex2]
        val botDifficulty2 = botDifficulties[playerIndex2]

        var botState1 = botDifficulties[playerIndex1]
        if (botState1 == null) {
            botState1 = 0
        }

        val tempVisual = playerSetupViews[playerIndex1].pawn.visual
        playerSetupViews[playerIndex1].pawn.visual = playerSetupViews[playerIndex2].pawn.visual
        playerSetupViews[playerIndex2].pawn.visual = tempVisual

        playerSetupViews[playerIndex1].state = playerSetupViews[playerIndex2].state
        playerSetupViews[playerIndex2].state = botState1

        playerNames[playerIndex1] = name2
        playerTypes[playerIndex1] = type2
        botDifficulties[playerIndex1] = botDifficulty2

        playerNames[playerIndex2] = name1
        playerTypes[playerIndex2] = type1
        botDifficulties[playerIndex2] = botDifficulty1

        if (networkMode) {
            if (localPlayerIndex == playerIndex1) {
                localPlayerIndex = playerIndex2
            } else if (localPlayerIndex == playerIndex2) {
                localPlayerIndex = playerIndex1
            }
        }

        selectedPlayer1 = null
        selectedPlayer2 = null
        playerSetupViews[playerIndex1].updatePlayerCard()
        playerSetupViews[playerIndex2].updatePlayerCard()

        playerSetupViews[playerIndex1].difficultyButton.isVisible = playerTypes[playerIndex1] == PlayerType.LOCAL
        playerSetupViews[playerIndex2].difficultyButton.isVisible = playerTypes[playerIndex2] == PlayerType.LOCAL
        updatePlayerSetupViews()

    }

    private fun randomizePlayerOrder() {

        val playerPackage = playerNames.indices.toList().shuffled()

        val oldNames = playerNames.toList()
        val oldTypes = playerTypes.toList()
        val oldDifficulties = botDifficulties.toList()

        val oldAvatars = playerNames.indices.map { playerSetupViews[it].pawn.visual }
        val oldStates = playerNames.indices.map { playerSetupViews[it].state }

        val oldLocalIndex = localPlayerIndex

        for(newIndex in playerPackage.indices){
            val oldIndex = playerPackage[newIndex]

            playerNames[newIndex] = oldNames[oldIndex]
            playerTypes[newIndex] = oldTypes[oldIndex]
            botDifficulties[newIndex] = oldDifficulties[oldIndex]

            playerSetupViews[newIndex].pawn.visual = oldAvatars[oldIndex]
            playerSetupViews[newIndex].state = oldStates[oldIndex]

            if(oldLocalIndex == oldIndex){
                localPlayerIndex = newIndex
            }
        }
        updatePlayerSetupViews()
    }

    /**
     * Enables or disabled network mode.
     *
     * Sets player count to 1 in network mode or to 2 in local mode.
     *
     * @param networkMode Whether this is a hosted online game or a fully local game.
     *
     * @see networkMode
     */
    fun setNetworkMode(lobbyMode: LobbyMode, desiredPlayerCount: Int, localPlayerIndex: Int?) {
        // Don't reset players if we go from local to local.
        if (this.lobbyMode == LobbyMode.LOCAL && lobbyMode == LobbyMode.LOCAL)
            return

        require((localPlayerIndex == null) == (lobbyMode == LobbyMode.LOCAL))
        { "localPlayerIndex should be null only for local games." }

        this.lobbyMode = lobbyMode
        this.localPlayerIndex = localPlayerIndex

        // Remove additional players.
        repeat(playerCount) {
            removePlayer()
        }

        // Add minimum players.
        repeat(desiredPlayerCount) {
            addPlayer()
        }

        startGameButton.isVisible = lobbyMode != LobbyMode.GUEST
        lobbyCode.isVisible = lobbyMode == LobbyMode.HOST
    }


    private fun updatePlayerSetupViews() {

//        val currentNames = playerNames.map { it.trim() }

        // val sortedName = currentNames.filter { it.isNotBlank() }.sorted()

        playerSetupViews.forEachIndexed { index, view ->

            view.scale = if (index == selectedPlayer1 || index == selectedPlayer2) 1.1 else 1.0

            view.isVisible = index < playerCount

            val type = if (index < playerTypes.size) playerTypes[index] else PlayerType.LOCAL

            view.remotePlayer = (type == PlayerType.REMOTE)

            val isLastVisible = (index == playerCount - 1)

            if (index < playerNames.size) {
                view.nameField.text = playerNames[index]
            }

            if (!networkMode) {
                view.addButton.isVisible = isLastVisible && playerCount < playerSetupViews.size
                view.difficultyButton.isVisible = true
            } else {
                view.addButton.isVisible = false
                view.removeButton.isVisible = false

                view.difficultyButton.isVisible = (index == localPlayerIndex)
            }



            view.removeButton.isVisible = isLastVisible && playerCount > 2


        }
    }

    private fun tryStartGame() {
        if (playerCount < 2) {
            //app.showDialog("Too few players", "Faraway requires at least 2 players.", DialogType.ERROR)
            return
        }

        if (randomPlayerOrder) randomizePlayerOrder()

        // val nullableBotDifficulties = botDifficulties.map { if(it == 0) null else it }

        println("tryStartGame begin")

        when (lobbyMode) {
            LobbyMode.LOCAL -> root.gameService.startGame(
                playerNames,
                botDifficulties,
                playerTypes,
                app.advancedMode
            )

            LobbyMode.HOST -> {
                root.networkService.startHostedGame(
                    playerNames,
                    playerTypes,
                    botDifficulties,
                    app.advancedMode
                )
            }

            LobbyMode.GUEST -> throw IllegalStateException("Cannot start a game in a joined lobby.")
        }

    }

    /**
     * Adjusts the GUI if a player joins in lobby
     */
    override fun refreshAfterPlayerAdjustment() {
        addPlayer()
        println("refreshAfterPlayerAdjustment in LobbyScene")
    }

    /**
     * Resets every playerView to default state after 
     * [service.GameService.endGame] is called
     */
    override fun refreshAfterEndGame(winner: Player?) {
        playerSetupViews.forEach { view ->
            view.resetToDefault()
        }
    }
}






