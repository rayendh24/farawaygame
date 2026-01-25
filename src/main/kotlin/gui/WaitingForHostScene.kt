package gui

import entity.PlayerType
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ImageVisual

/**
 * Contains components for a scene when a
 * player waits for the host
 * @property app a reference to [FarawayApplication]
 * @property rootService a reference to [RootService], allows us to bridge GUI with service layer
 */
class WaitingForHostScene(
    private val app: FarawayApplication,
    private val rootService: RootService
) : MenuScene(1920, 1080), Refreshable {

    private val mainBackground = Label(
        posX = 0,
        posY = 0,
        width = 1920,
        height = 1080,
        visual = ImageVisual("backgrounds/main_background.png")
    )

    val waitingLabel = Label(
        width = 475,
        height = 47,
        posX = 722,
        posY = 699,
        visual = ImageVisual("buttons/blankButton.png"),
        text = "WAITING FOR HOST",
        font = Font(
            size = 16,
            color = Color(0x3A213E),
            family = "Inter",
            fontWeight = Font.FontWeight.EXTRA_BOLD
        )
    )

    val eclipseLabel = Label(
        width = 200,
        height = 200,
        posX = 860,
        posY = 773,
        visual = ImageVisual("loading/eclipse.svg")
    )

    var state = 0

    val visuals = listOf(
        "buttons/bot_Deselected.png",
        "buttons/bot_Selected.png",
        "buttons/bot_Hard.png"
    )

    val difficultyButton = Label(
        posX = 500,
        posY = 500,
        width = 100,
        height = 100,
        visual = ImageVisual(visuals[state])
    ).apply {
        onMouseClicked = {
            app.playSound(app.clickSfx)
            state = (state + 1) % visuals.size
            visual = ImageVisual(visuals[state])
            val client = checkNotNull(app.rootService.networkService.currentClient)
            client.botDifficulty = state

            val index = client.joinedPlayers.indexOf(client.playerName)
            if (state % visuals.size == 1) {
                if (index != -1 && index < client.playerTypes.size) {
                    client.playerTypes[index] = PlayerType.BOT
                }
            }
            else{
                client.playerTypes[index] = PlayerType.LOCAL
            }
        }
    }


    init {
        rootService.addRefreshable(this)

        addComponents(
            mainBackground,
            waitingLabel,
            eclipseLabel,
            difficultyButton
        )
    }

    /**
     * Shows the game menu after host is ready?
     */
    override fun refreshAfterStartGame() {
        println("refresh client called")
        app.showGameScene(app.farAwayScene)
    }

}
