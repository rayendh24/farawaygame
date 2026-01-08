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



class StartGameTest {
  private lateinit var rootService : RootService
  private lateinit var testRefreshable : TestRefreshable
  private lateinit var playerNames : List<String>
  private lateinit var botDifficulties : List<Int?>
  private lateinit var playerTypes : List<PlayerType>

  @BeforeTest
  fun setup() {
    rootService             = RootService()
    testRefreshable         = TestRefreshable(rootService)

    rootService.addRefreshable(testRefreshable)


    playerNames             = listOf("Phoenix Wright", "Miles Edgeworth")
    botDifficulties         = listOf(null,null)
    playerTypes             = listOf(PlayerType.LOCAL, PlayerType.LOCAL)

    testRefreshable.reset()

  }

  @Test
  fun startGame_WithoutPlayerNames() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        listOf(), botDifficulties, 
        playerTypes, false
      )
    }
  }

  @Test
  fun startGame_WithoutBotDifficulties() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, listOf(), 
        playerTypes, false
      )
    }
  }

  @Test
  fun startGame_WithoutPlayerTypes() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, botDifficulties, 
        listOf(), false
      )
    }
  }

  @Test
  fun startGame_WithDifferentListSizes() {
    assertThrows<IllegalArgumentException> {
      rootService.gameService.startGame(
        playerNames, listOf(null), 
        playerTypes, false
      )
    }
  }

  @Test
  fun startGame_BotsAndHumansHaveWrongDifficulties() {
    assertThrows<IllegalStateException> {
      rootService.gameService.startGame(
        playerNames, listOf(1,1),
        playerTypes, false
      )
    }

    assertThrows<IllegalStateException> {
      rootService.gameService.startGame(
        playerNames, botDifficulties,
        listOf(PlayerType.BOT,PlayerType.BOT), false
      )
    }
  }

  @Test
  fun startGameCreatesRegionCardStack() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    val cardsAtPlayersHand = 3 * state.players.size
    val regionCardsAtBoard = state.players.size + 1
    val remainingCardsAtStack = 68 - (cardsAtPlayersHand + regionCardsAtBoard)

    assertEquals(remainingCardsAtStack, state.drawPileRegion.size,
    "There should be ${remainingCardsAtStack} region cards in the stack")
  }

  @Test
  fun startGameCreatesSanctuaryCardStack() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    println(state.drawPileSanctuary.size)
    assertEquals(45, state.drawPileSanctuary.size, "There should be 45 sancutary cards")
  }

  @Test
  fun startGameCreatesPlayersCorrectly() {
    rootService.gameService.startGame(playerNames, botDifficulties, playerTypes, false)

    val game = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    for(i in 0 .. 1) {
      assertEquals(playerNames[i], state.players[i].name)
      assertEquals(botDifficulties[i], state.players[i].botDifficulty)
      assertEquals(playerTypes[i], state.players[i].type)
    }
  }

  @Test
  fun startGameDealsRightAmountOfCardsWithRightPhase() {
    rootService.gameService.startGame(playerNames, botDifficulties,
    playerTypes, false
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
    playerTypes, true
  )

  game  = checkNotNull(rootService.currentGame)
  state = checkNotNull(game.currentState)

  for(player in state.players) {
    assertEquals(5, player.hand.size, "In advanced version every player should have 5 cards")
  }
  assertEquals(Phase.SELECT_STARTING_HAND, state.phase)
  }

  @Test
  fun startGameCallsRefreshable() {
    assertFalse(testRefreshable.refreshAfterStartGameCalled)
    rootService.gameService.
    startGame(playerNames, botDifficulties, playerTypes, false)
    assertTrue(testRefreshable.refreshAfterStartGameCalled)
  }

  @Test
  fun startGameFillsTheCenter() {
    rootService.gameService.
    startGame(playerNames, botDifficulties, playerTypes, false)

    val game  = checkNotNull(rootService.currentGame)
    val state = checkNotNull(game.currentState)

    assertTrue(state.availableRegionCards.isNotEmpty())
  }


}
