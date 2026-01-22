package gui

import service.Refreshable
import service.RootService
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
 * Contains the components for lobby scene when a player
 * hosts a game
 */
class CreateHostLobbyScene(
    private val app: FarawayApplication,
    private val rootService: RootService
) :
    MenuScene(
        1920,
        1080,
        ColorVisual.TRANSPARENT
    ), Refreshable {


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

    private val lobbyCodeFrame = Label(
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

    private val createButton = Button(
        posX = 722,
        posY = 951,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "CREATE",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )    ).apply{
        isDisabled = true
        onMouseClicked = {
            val name = nameInput.text.trim()
            val lobbyCode = lobbyCodeInput.text.trim()
            val secretInput = secretInput.text.trim()

            // root.networkService.hostGame(serverInput.text, secretInput.text, lobbyCodeInput.text)
        }
    }

    private val backButton = Button(
        posX = 722,
        posY = 950,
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
        )    ).apply{
        onMouseClicked = {
            nameInput.text = ""
            lobbyCodeInput.text = ""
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
        )    ).apply {

        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = lobbyCodeInput.text.isBlank() || secretInput.text.isBlank() || text.isBlank()
        }


    }

    private val lobbyCodeInput: TextField = TextField(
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
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || secretInput.text.isBlank() || text.isBlank()
        }

    }

    private val secretInput: TextField = TextField(
        posX = 722,
        posY = 825,
        width = 475,
        height = 47,
        text = "",
        prompt = "SECRET INPUT",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 15


        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || lobbyCodeInput.text.isBlank() || text.isBlank()
        }

    }

    private val serverInput: TextField = TextField(
        posX = 722,
        posY = 888,
        width = 475,
        height = 47,
        text = "",
        prompt = "SERVER INPUT",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 15


        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || lobbyCodeInput.text.isBlank() || text.isBlank()
        }
    }

    init {

        addComponents(
            mainBackground,
            nameFrame,
            lobbyCodeFrame,
            secretInputFrame,
            serverInputFrame,
            nameInput,
            lobbyCodeInput,
            secretInput,
            serverInput,
            createButton,
            backButton
        )

    }

    /**
     * Generates a new 4-character lobby code while avoiding ambiguous characters
     * and sets it to the lobbyCodeInput field in uppercase.
     */
    fun generateNewCode() {
        val chars = (('0'..'9') + ('a'..'z')).filter { it !in setOf('i', 'l', '0', 'o', 's', '5') }
        val code = (1..4).map { chars.random() }.joinToString("")
        lobbyCodeInput.text = code.uppercase()
    }

//    override fun refreshAfterConnectionStateChange(newState: ConnectionState) {
//        if (newState == ConnectionState.WAITING_FOR_GUESTS) {
//            app.lobbyScene.setNetworkMode(LobbyMode.HOST, 1, 0)
//            app.showMenuScene(app.lobbyScene)
//        }
//    }



}
