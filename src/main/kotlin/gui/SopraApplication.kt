package gui

import tools.aqua.bgw.core.BoardGameApplication
import service.RootService
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import java.io.BufferedInputStream

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {


    val clickSfx = "audio/Click1.wav"
    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */
    val rootService: RootService = RootService()

    /**
     * The main game scene displayed in the application.
     */
    private val helloScene = HostLobbyScene(this, rootService)

    /**
     */
    init {
        this.showMenuScene(helloScene, 0)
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

