package service

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertContains
import kotlin.test.assertNotNull
import kotlin.test.assertNotEquals
import java.io.File
import kotlinx.serialization.json.Json
import entity.*

/**
 * Contains the tests for the [service.PlayerActionService.saveGame] function
 */
class SaveGameTest {
  private lateinit var rootService : RootService
  private val testSaveFile = File("savegame.json")

  /**
   * Sets up some of the objects we need at tests
   */
  @BeforeEach
  fun setup() {
    rootService = RootService()
    if(testSaveFile.exists()) {
      testSaveFile.delete()
    }
  }

  /**
   * Cleans up the test save file after each test
   */
  @AfterEach
  fun cleanup() {
    if(testSaveFile.exists()) {
      testSaveFile.delete()
    }
  }

  /**
   * Tests a successful game save
   */
  @Test
  fun saveGameSuccessfully() {
    val player1 = Player(
      score = 10,
      name  = "Max",
      type  = PlayerType.LOCAL
    )
    val player2 = Player(
      score = 20,
      name  = "Marie",
      type  = PlayerType.LOCAL
    )
    val gameState = GameState(
      currentPlayer = 0,
      currentRound  = 10,
      phase         = Phase.PLAY_HAND_CARD
    )
    gameState.players.addAll(listOf(player1,player2))
    val game = FarawayGame()
    game.currentState = gameState
    rootService.currentGame = game

    rootService.playerActionService.saveGame()

    //Verify that the save file was created
    assertTrue(testSaveFile.exists())
    assertTrue(testSaveFile.length() > 0)

    val savedData = testSaveFile.readText()
    assertNotNull(savedData)
    assertTrue(savedData.contains("Max"))
    assertTrue(savedData.contains("Marie"))
  }

  /**
   * Tests if an exception is thrown when
   * [service.RootService.currentGame] is null
   */
  @Test
  fun saveGameCurrentGameIsNull() {
    rootService.currentGame = null
    assertThrows<IllegalStateException> {
      rootService.playerActionService.saveGame()
    }
  }

  /**
   * Tests if the old data is overwritten by new data when saved
   */
  @Test
  fun saveGameOverwritesData() {
    val player1 = Player(
      score = 10,
      name  = "Max",
      type  = PlayerType.LOCAL
    )
    val player2 = Player(
      score = 20,
      name  = "Marie",
      type  = PlayerType.LOCAL
    )
    val gameState1 = GameState(
      currentPlayer = 0,
      currentRound  = 10,
      phase         = Phase.PLAY_HAND_CARD
    )
    gameState1.players.addAll(listOf(player1,player2))
    val game1 = FarawayGame()
    game1.currentState = gameState1
    rootService.currentGame = game1

    rootService.playerActionService.saveGame()
    val firstSaveData = testSaveFile.readText()
    val firstSaveSize = testSaveFile.length()

    gameState1.players.add(
      Player(
        score = 30,
        name  = "LeBron",
        type  = PlayerType.LOCAL
      )
    )

    rootService.playerActionService.saveGame()
    val secondSaveData = testSaveFile.readText()
    val secondSaveSize = testSaveFile.length()

    // Compare the content and size of save files
    assertNotEquals(firstSaveData,secondSaveData)
    assertNotEquals(firstSaveSize,secondSaveSize)
    assertTrue(secondSaveData.contains("LeBron"))
  }

}
