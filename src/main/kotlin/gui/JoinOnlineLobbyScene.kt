package gui

import service.Refreshable
import service.RootService
import  service.network.*
import  gui.types.LobbyMode
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual

/**
 * Contains the components for a lobby scene
 * when a player joins an online game
 * @property app a reference to [FarawayApplication]
 * @property rootService a reference to [RootService],
 * allows us to bridge GUI with service layer
 */
class JoinOnlineLobbyScene(
    private val app: FarawayApplication, private val rootService: RootService
) : MenuScene(1920, 1080), Refreshable {

    private val mainBackground = Label(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080,
        visual = ImageVisual("backgrounds/main_background.png")
    )

    private val nameFrame = Label(
        posX = 722,
        posY = 699,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
    )

    private val sessionIDFrame = Label(
        posX = 722,
        posY = 762,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
    )

    private val secretInputFrame = Label(
        posX = 722,
        posY = 825,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
    )

    private val serverInputFrame = Label(
        posX = 722,
        posY = 888,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
    )

    private val joinButton = Button(
        posX = 722,
        posY = 951,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "JOIN",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        isDisabled = true
        onMouseClicked = {
            val name = nameInput.text.trim()
            val sessionID = sessionIDInput.text.trim()
            val secretInput = secretInput.text.trim()

                rootService.networkService.joinGame(serverInput.text.trim(), secretInput, sessionID, name)
                app.showMenuScene(app.waitingForHostScene)
        }
    }


    private val backButton = Button(
        posX = 722,
        posY = 1014,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "BACK",
        alignment = Alignment.CENTER,
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        onMouseClicked = {
            nameInput.text = ""
            sessionIDInput.text = ""
            secretInput.text = ""
            app.showMenuScene(app.newGameMenuScene)
        }

    }

    private val nameInput: TextField = TextField(
        posX = 722,
        posY = 699,
        width = 400,
        height = 47,
        text = "",
        prompt = "NAME",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {

        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onTextChanged = {
            if (text.length > maxNameLength) {
                text = ""
            }
            joinButton.isDisabled = sessionIDInput.text.isBlank() || secretInput.text.isBlank() || text.isBlank()
        }

    }

    private val sessionIDInput: TextField = TextField(
        posX = 722,
        posY = 762,
        width = 475,
        height = 47,
        text = "",
        prompt = "SESSION ID",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 15

        onTextChanged = {
            if (text.length > maxNameLength) {
                text = ""
            }
            joinButton.isDisabled = nameInput.text.isBlank() || secretInput.text.isBlank() || text.isBlank()
        }

    }

    private val secretInput: TextField = TextField(
        posX = 722,
        posY = 825,
        width = 475,
        height = 47,
        text = "SoFarAway",
        prompt = "SECRET",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 15


        onTextChanged = {
            if (text.length > maxNameLength) {
                text = ""
            }
            joinButton.isDisabled = nameInput.text.isBlank() || sessionIDInput.text.isBlank() || text.isBlank()
        }
    }

    private val serverInput: TextField = TextField(
        posX = 722,
        posY = 888,
        width = 475,
        height = 47,
        text = "sopra.cs.tu-dortmund.de:80/bgw-net/connect",
        prompt = "SERVER INPUT",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    ).apply {
        visual = ColorVisual.TRANSPARENT
    }

    init {

        addComponents(
            mainBackground,
            nameFrame,
            sessionIDFrame,
            secretInputFrame,
            nameInput,
            sessionIDInput,
            secretInput,
            serverInputFrame,
            serverInput,
            joinButton,
            backButton
        )
    }

    override fun refreshAfterConnectionStateChange(newState: ConnectionState) {
        if (newState == ConnectionState.WAITING_FOR_INIT) {
            val client = checkNotNull(rootService.networkService.currentClient) { "No client found." }
            val playerId = client.joinedPlayers.size


            app.lobbyScene.setNetworkMode(LobbyMode.GUEST, playerId, playerId)
            app.showMenuScene(app.waitingForHostScene)
        }
    }


}
