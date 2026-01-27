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
                        if(networkMode){
                            val client = checkNotNull(app.rootService.networkService.currentClient)
                            client.botDifficulty = botDifficulties[id]
                        }
                    }else{
                        playerTypes[id] = PlayerType.LOCAL

                        if(networkMode){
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

        val playerType = if (!networkMode || localPlayerIndex == index) {
            PlayerType.LOCAL
        } else {
            PlayerType.REMOTE
        }

        var playerName = " "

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
        }
        else {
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

        updatePlayerSetupViews()
    }

    private fun randomizePlayerOrder() {

        val playerPackage = mutableListOf<PlayerConfig>()

        for (i in playerNames.indices) {
            val name = playerNames[i]
            val type = playerTypes[i]
            val botDifficulty = botDifficulties[i]

            val player = PlayerConfig(name, type, botDifficulty)


            playerPackage.add(player)

        }
        playerPackage.shuffle()

        println(playerNames.size)

        for (i in playerPackage.indices) {
            println(i)
            playerNames[i] = playerPackage[i].name
            playerTypes[i] = playerPackage[i].type
            botDifficulties[i] = playerPackage[i].botDifficulty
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
            view.isVisible = index < playerCount

            val type = if (index < playerTypes.size) playerTypes[index] else PlayerType.LOCAL

            view.remotePlayer = (type == PlayerType.REMOTE)

            val isLastVisible = (index == playerCount - 1)

            if (index < playerNames.size) {
                view.nameField.text = playerNames[index]
            }

            if (!networkMode) {
                view.addButton.isVisible = isLastVisible && playerCount < playerSetupViews.size
            } else {
                view.addButton.isVisible = false
                view.removeButton.isVisible = false
                if (index > 0) {
                    view.difficultyButton.isVisible = false
                }
            }



            view.removeButton.isVisible = isLastVisible && playerCount > 2

            if (index < playerNames.size) {
                val fullName = playerNames[index]
                val name = fullName.trim()

//                val avatarIndex = if (name.isNotBlank()) {
//                    sortedName.indexOf(name) + 1
//                } else {
//                    index + 1
//                }
            }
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

    override fun refreshAfterPlayerAdjustment() {
        addPlayer()
        println("refreshAfterPlayerAdjustment in LobbyScene")
    }
}




