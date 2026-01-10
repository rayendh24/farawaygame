package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.ImageVisual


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

    private val inputFont = Font(
        size = 22,
        color = Color.BLACK,
        family = "Rag",
        fontWeight = Font.FontWeight.BOLD
    )

    private val nameFrame = Label(
        posX = 722,
        posY = 700,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png")
    )

    private val sessionIDFrame = Label(
        posX = 722,
        posY = 762,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png")
    )

    private val gameIDFrame = Label(
        posX = 722,
        posY = 825,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/blankButton.png")
    )

    private val createButton = Button(
        posX = 722,
        posY = 887,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/createButton.png")
    ).apply{
        isDisabled = true
        onMouseClicked = {
            val name = nameInput.text.trim()
            val sessionID = sessionIDInput.text.trim()
            val gameID = gameIDInput.text.trim()

//            Thread {
//                rootService.networkService.hostGame(name, sessionID, gameID)
//            }
        }
    }

    private val nameDisplay = Label(
    )

    private val backButton = Button(
        posX = 722,
        posY = 949,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/exitButton.png")
    ).apply{
        onMouseClicked = {
            //app.showMenuScene(newGameMenuScene)
        }

    }

    private val nameInput: TextField = TextField(
        posX = 722,
        posY = 700,
        width = 400,
        height = 47,
        text = "",
        prompt = "NAME",
        font = inputFont,
    ).apply {
        isVisible = false
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = sessionIDInput.text.isBlank() || gameIDInput.text.isBlank() || text.isBlank()
        }


    }

    private val sessionIDInput: TextField = TextField(
        posX = 722,
        posY = 762,
        width = 475,
        height = 47,
        text = "",
        prompt = "SESSION ID",
        font = inputFont
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8


        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || gameIDInput.text.isBlank() || text.isBlank()
        }

    }

    private val gameIDInput: TextField = TextField(
        posX = 722,
        posY = 825,
        width = 475,
        height = 47,
        text = "",
        prompt = "GAME ID",
        font = inputFont
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8


        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || sessionIDInput.text.isBlank() || text.isBlank()
        }

    }

    init {

        addComponents(
            mainBackground,
            nameFrame,
            sessionIDFrame,
            gameIDFrame,
            nameInput,
            sessionIDInput,
            gameIDInput,
            createButton,
            backButton
        )

    }

}