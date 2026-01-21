package gui

import entity.Player
import service.Refreshable
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication
import tools.aqua.bgw.util.Font
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import java.io.BufferedInputStream





/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */

class FarawayApplication : BoardGameApplication("FarAway"), Refreshable {


    var advancedMode: Boolean = false

    val clickSfx = "audio/Click1.wav"
    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */

    val rootService: RootService = RootService()

    /**
     * The main game scene displayed in the application.
     */

    val newGameMenuScene = NewGameMenuScene(this, rootService)

    val createHostLobbyScene = CreateHostLobbyScene(this, rootService)

    val joinOnlineLobbyScene = JoinOnlineLobbyScene(this, rootService)

    val lobbyScene = LobbyScene(this, rootService)

    val waitingForHostScene = WaitingForHostScene(this, rootService)

    val farAwayScene = FarAwayScene(this, rootService)

    val gameFinishedMenuScene = GameFinishedMenuScene(this, rootService)

    init {
        loadFont("font/Inter.ttf", "Inter", Font.FontWeight.EXTRA_BOLD)

        rootService.addRefreshables(
            this,
            newGameMenuScene,
            createHostLobbyScene,
            joinOnlineLobbyScene,
            lobbyScene,
            waitingForHostScene,
            farAwayScene,
            gameFinishedMenuScene
            )

        showMenuScene(newGameMenuScene)

    }

    /**
     * Hides the menu scene and displays the gameScene
     */
    override fun refreshAfterStartGame() {
        hideMenuScene(800)
        showGameScene(farAwayScene)
    }

    // TODO: Change winner to a LinkedHashMap to link the player to a list 
    // of points for every card the player played so we can fill scoreboard accordingly
    /**
     * shows the game end menu scene
     */
    override fun refreshAfterEndGame(playersWithScores : MutableList<Pair<Player,List<Int>>>){
        showMenuScene(gameFinishedMenuScene)

    }

    /**
     * Plays a sound effect from the provided path. Ogg files recommended.
     *
     * @param path The path to the sound effect.
     *
     * @throws IllegalArgumentException If the provided path does not lead to a valid sound effect file.
     */
    fun playSound(path: String) {

        Thread {
            val inputStream = this::class.java.classLoader.getResourceAsStream(path)
            checkNotNull(inputStream) { "Sound not found at path: $path." }

            BufferedInputStream(inputStream).use { input ->
                val baseStream = AudioSystem.getAudioInputStream(input)
                val baseFormat = baseStream.format

                // Convert to PCM format so the AudioSystem can handle it.
                val decodedFormat = AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.sampleRate,
                    16,
                    baseFormat.channels,
                    baseFormat.channels * 2,
                    baseFormat.sampleRate,
                    baseFormat.isBigEndian
                )

                val decodedStream = AudioSystem.getAudioInputStream(decodedFormat, baseStream)
                val clip = AudioSystem.getClip()
                clip.open(decodedStream)
                clip.start()
            }
        }.start()
    }

}
