package service

import kotlin.test.Test
import kotlin.test.BeforeTest
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.IllegalArgumentException
import kotlin.collections.listOf
import kotlin.checkNotNull
import java.io.File
import kotlinx.serialization.json.Json

import entity.*
import service.TestRefreshable


/**
 * This class contains the test functions for [GameService.startGame]
 */
class StartGameTest {
  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var playerNames : List<String>
  private lateinit var botDifficulties : List<Int?>
  private lateinit var playerTypes : List<PlayerType>
  private lateinit var avatarIndices : List<Int>

  /**
   * This function sets up data we use for the tests
   */
  @BeforeTest
  fun setup() {
    rootService             = RootService()
    testRefreshable         = TestRefreshable(rootService)

    rootService.addRefreshable(testRefreshable)


    playerNames             = listOf("Phoenix Wright", "Miles Edgeworth")
    botDifficulties         = listOf(null,null)
    playerTypes             = listOf(PlayerType.LOCAL, PlayerType.LOCAL)
    avatarIndices           = listOf(1, 2)

    testRefreshable.reset()

  }

  /**
   * Tests if function throws IllegalArgumentException
   * if an empty list as a parameter for player names
   */
  @Test
  fun startGame_WithoutPlayerNames() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        listOf(), botDifficulties, 
        playerTypes, avatarIndices, false
      )
    }
  }

  /**
   * Tests if function throws IllegalArgumentException
   * if an empty list as a parameter for bot difficulties
   */
  @Test
  fun startGame_WithoutBotDifficulties() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, listOf(), 
        playerTypes, avatarIndices, false
      )
    }
  }

  /**
   * Tests if function throws IllegalArgumentException
   * if an empty list as a parameter for player types
   */
  @Test
  fun startGame_WithoutPlayerTypes() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, botDifficulties, 
        listOf(), avatarIndices, false
      )
    }
  }
  /**
   * Tests if function throws IllegalArgumentException
   * if parameters have different sizes
   */
  @Test
  fun startGame_WithDifferentListSizes() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, listOf(null), 
        playerTypes, avatarIndices,false
      )
    }
  }
  /**
   * Tests if function throws IllegalStateException
   * if a bot has null as botDifficulty or the botDifficulty
   * of a human player is not null
   */
  @Test
  fun startGame_BotsAndHumansHaveWrongDifficulties() {
    assertThrows<IllegalStateException> {
      rootService.gameService.startGame(
        playerNames, listOf(1,1),
        playerTypes, avatarIndices, false
      )
    }

    assertThrows<IllegalStateException> {
      rootService.gameService.startGame(
        playerNames, botDifficulties,
        listOf(PlayerType.BOT,PlayerType.BOT), avatarIndices,
          false
      )
    }
  }

  /**
   * Tests if [GameState.drawPileRegion] is created properly
   */
  @Test
  fun startGameCreatesRegionCardStack() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, avatarIndices,
        false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    val cardsAtPlayersHand = 3 * state.players.size
    val regionCardsAtBoard = state.players.size + 1
    val remainingCardsAtStack = 68 - (cardsAtPlayersHand + regionCardsAtBoard)

    assertEquals(remainingCardsAtStack, state.drawPileRegion.size,
    "There should be ${remainingCardsAtStack} region cards in the stack")
  }

  /**
   * Tests if [GameState.drawPileSanctuary] is created properly
   */
  @Test
  fun startGameCreatesSanctuaryCardStack() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, avatarIndices,
        false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    println(state.drawPileSanctuary.size)
    assertEquals(45, state.drawPileSanctuary.size, "There should be 45 sancutary cards")
  }

  /**
   * Tests if [Player]s are created properly
   */
  @Test
  fun startGameCreatesPlayersCorrectly() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, avatarIndices,
        false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    for(i in 0 .. 1) {
      assertEquals(playerNames[i], state.players[i].name)
      assertEquals(botDifficulties[i], state.players[i].botDifficulty)
      assertEquals(playerTypes[i], state.players[i].type)
    }
  }

  /**
   * Test if every [Player] has right amount of [RegionCard]s 
   * in [Player.hand] depending on the game phase
   */
  @Test
  fun startGameDealsRightAmountOfCardsWithRightPhase() {
    rootService.gameService.startGame(playerNames, botDifficulties,
    playerTypes, avatarIndices, false
  )

  var game = checkNotNull(rootService.currentGame)
  var state = checkNotNull(game.currentState)

  for(player in state.players) {
    assertEquals(3, player.hand.size)
  }
  assertEquals(Phase.PLAY_HAND_CARD, state.phase)

  rootService.currentGame = null

  rootService.gameService.startGame(
    playerNames, botDifficulties,
    playerTypes, avatarIndices,true
  )

  game  = checkNotNull(rootService.currentGame)
  state = checkNotNull(game.currentState)

  for(player in state.players) {
    assertEquals(5, player.hand.size, "In advanced version every player should have 5 cards")
  }
  assertEquals(Phase.SELECT_STARTING_HAND, state.phase)
  }

  /**
   * Tests if function calls the refreshable
   */
  @Test
  fun startGameCallsRefreshable() {
    assertFalse(testRefreshable.refreshAfterStartGameCalled)
    rootService.gameService.
    startGame(playerNames, botDifficulties, playerTypes, avatarIndices,
        false)
    assertTrue(testRefreshable.refreshAfterStartGameCalled)
  }

  /**
   * Tests if [GameState.availableRegionCards] has 1 more [RegionCard]
   * than the amount of [Player]s in the game
   */
  @Test
  fun startGameFillsTheCenter() {
    rootService.gameService.
    startGame(playerNames, botDifficulties, playerTypes, avatarIndices,
        false)

    val game  = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    assertTrue(state.availableRegionCards.isNotEmpty())
    assertEquals(state.players.size + 1, state.availableRegionCards.size)
  }


}
