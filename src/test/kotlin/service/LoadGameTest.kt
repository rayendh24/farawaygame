package service
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.IllegalArgumentException
import kotlin.IllegalStateException
import kotlin.collections.mutableListOf
import org.junit.jupiter.api.assertThrows
import service.TestRefreshable
import java.io.File
import kotlinx.serialization.json.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.SerializationException
import entity.*


/**
 * This class contains the tests for [PlayerActionService.loadGame]
 */
class LoadGameTest  {
  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var testSaveFile : File
  private lateinit var json : Json

  /**
   * Sets up some data we use in tests
   */
  @BeforeEach
  fun setup() {
    rootService = RootService()
    testRefreshable = TestRefreshable(rootService)
    rootService.addRefreshable(testRefreshable)
    val testDir = File("src/test/resources/service/testSaveGames")
    testDir.mkdirs()
    testSaveFile = File(testDir, "saveGame.json")
    json = Json { prettyPrint = true }
  }

  /**
   * Cleans up created save file after each test
   */
  @AfterEach
  fun cleanup() {
    if(testSaveFile.exists()) {
      testSaveFile.delete()
    }
    testRefreshable.reset()
  }

  /**
   * Tests the functionality of [playerActionService.loadGame]
   */
  @Test
  fun testLoadGameSuccessfully() {
    val player1 = Player(score = 10, name = "Alice", type = PlayerType.LOCAL)
    player1.apply {
      hand.add(
        RegionCard(
          regionTime = 45,
          night = false,
          questPoints = 10,
          clue = false,
          color = Color.RED,
          conditions = listOf(Symbol.ANIMAL,Symbol.MINERAL)
        )
      )
    }
    val player2 = Player(score = 15, name = "Bob", type = PlayerType.LOCAL)
    val gameState = GameState(currentPlayer = 1, currentRound = 3, phase = Phase.SELECT_REGION_CARD)
    gameState.players.addAll(listOf(player1, player2))

    val previousState = gameState.clone()
    previousState.currentRound = 2

    val game = FarawayGame()
    game.currentState = gameState
    game.undoStack.add(previousState)

    testSaveFile.writeText(json.encodeToString(game))

    assertFalse(testRefreshable.refreshAfterLoadGameCalled)

    // Ensure that the currentGame is null
    rootService.currentGame = null
    rootService.playerActionService.loadGame(testSaveFile)

    assertTrue(testRefreshable.refreshAfterLoadGameCalled)

    val loadedGame = checkNotNull(rootService.currentGame)
    val loadedState =checkNotNull(loadedGame.currentState) 
    { "State of the loaded game shouldn't be null" }

    assertEquals(1, loadedState.currentPlayer)
    assertEquals(3, loadedState.currentRound)
    assertEquals(Phase.SELECT_REGION_CARD, loadedState.phase)
    assertEquals("Alice", loadedState.players.get(0).name)
    assertEquals("Bob", loadedState.players.get(1).name)
    assertEquals(10, loadedState.players.get(0).score)
    assertEquals(15, loadedState.players.get(1).score)
  }

  /**
   * Tests if function throws IllegalArgumentException
   * if the save file doesn't exist
   */
  @Test
  fun testLoadGameFileDoesNotExist() {
    val nonExistentFile = File("nonexistent_file.json")
    if(nonExistentFile.exists()) nonExistentFile.delete()

    assertThrows<IllegalArgumentException> {
      rootService.playerActionService.loadGame(nonExistentFile)
    }
  }

  /**
   * Tests if the function throws IllegalArgumentException
   * if the savegame file is empty
   */
  @Test
  fun testLoadGameEmptyFile() {
    testSaveFile.writeText("")
    assertThrows<IllegalArgumentException> {
      rootService.playerActionService.loadGame(testSaveFile)
    }
  }

  /**
   * Tests if the function throws SerializationException
   * if the save game contains invalid JSON
   */
  @Test
  fun testLoadGameInvalidJson() {
    testSaveFile.writeText(
      """
      {
        "name": "Alice",
        "score": 40,
      }
      """.trimIndent()
    )

    assertThrows<SerializationException> {
      rootService.playerActionService.loadGame(testSaveFile)
    }
  }

  /**
   * Tests if the loadGame() calls the refreshable
   */
  @Test
  fun testLoadGameCallsRefreshable() {
    assertFalse(testRefreshable.refreshAfterLoadGameCalled,
    "The refreshable should've been false")
    val game  : FarawayGame = FarawayGame()
    game.currentState = GameState(
      currentPlayer = 0,
      currentRound  = 1,
      phase         = Phase.SELECT_SANCTUARY_CARD
    )
    testSaveFile.writeText(json.encodeToString(game))
    rootService.playerActionService.loadGame(testSaveFile)
    assertTrue(testRefreshable.refreshAfterLoadGameCalled)
  }


}
