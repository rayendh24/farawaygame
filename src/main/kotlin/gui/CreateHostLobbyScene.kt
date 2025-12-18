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
        ImageVisual("backgrounds/main_background.png")
    ), Refreshable {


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
        onMouseClicked = {
            val name = nameInput.text.trim()
            val sessionID = sessionIDInput.text.trim()
            val gameID = gameIDInput.text.trim()
            Thread {
                //rootService.networkService.hostGame(name, sessionID, gameID)
            }
        }
    }

    private val exitButton = Button(
        posX = 722,
        posY = 949,
        width = 475,
        height = 47,
        visual = ImageVisual("buttons/exitButton.png")
    ).apply{
        onMouseClicked = {
            app.exit()
        }

    }

    private val toolTipLabel = Label(
        width = 200,
        height = 30,
        font = Font(size = 11, color = Color(0, 0, 0), family = "Rag-Regular"),
        visual = ColorVisual.TRANSPARENT
    ).apply {
        isVisible = false
    }


    private val nameInput: TextField = TextField(
        posX = 722,
        posY = 700,
        width = 400,
        height = 47,
        text = "",
        prompt = "NAME",
        font = Font(size = 16, color = Color(0, 0, 0), family = "Rag-Regular")
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onMouseEntered = {
            toolTipLabel.text = "Maximal $maxNameLength Zeichen"

            toolTipLabel.posX = this.posX
            toolTipLabel.posY = this.posY + this.height
            toolTipLabel.isVisible = true
        }

        onMouseExited = {
            toolTipLabel.isVisible = false
        }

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
        font = Font(size = 16, color = Color(0, 0, 0), family = "Rag-Regular"),
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onMouseEntered = {
            toolTipLabel.text = "Example ..."

            toolTipLabel.posX = this.posX
            toolTipLabel.posY = this.posY + this.height
            toolTipLabel.isVisible = true
        }

        onMouseExited = {
            toolTipLabel.isVisible = false
        }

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
        font = Font(size = 16, color = Color(0, 0, 0), family = "Rag-Regular"),
    ).apply {
        visual = ColorVisual.TRANSPARENT

        val maxNameLength = 8

        onMouseEntered = {
            toolTipLabel.text = "Example ..."

            toolTipLabel.posX = this.posX
            toolTipLabel.posY = this.posY + this.height
            toolTipLabel.isVisible = true
        }

        onMouseExited = {
            toolTipLabel.isVisible = false
        }

        onTextChanged = {
            if(text.length > maxNameLength){
                text = ""
            }
            createButton.isDisabled = nameInput.text.isBlank() || sessionIDInput.text.isBlank() || text.isBlank()
        }

    }

}