package service

import entity.*
import kotlin.checkNotNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.SerializationException
import java.io.File
import java.io.IOException
import org.slf4j.LoggerFactory

/**
 * Service layer class providing the logic for the possible actions a player can perform in Faraway.
 *
 * @param rootService The [RootService] instance to access other service methods and the entity layer.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {
    /**
     * Our logger for information and debugging
     */
    private val logger = LoggerFactory.getLogger(PlayerActionService::class.java)

    /**
     * Finalizes the player's starting hand by selecting a specific subset of cards from the initially dealt cards.
     * This is primarily used for the advanced game variant (drafting the start hand),
     * otherwise the cards are dealt to the player by system (No drafting needed).
     *
     * @param handCards The list of cards the player has chosen to keep (or rather,  received).
     *
     * Preconditions:
     * - The GameState must be `INITIALIZED` and `ACTIVE`
     * - The `handCards` list must contain the valid number of cards according to the rules (e.g., 3 cards).
     *
     * Postconditions:
     * - The player's hand is updated to contain only the cards in `handCards`.
     * - Any unselected cards are removed from the game and goes under the region card pile.
     * - Once all players have made their selection, the game transitions to endPhase() and the first active round.
     * - The `refresh` methods are called to reflect the new game state.
     *
     * @returns This method has no return value (`Unit`).
     * @param handCards: A list of [RegionCard]s
     * @throws IllegalStateException If the game is not initialized or active (optionally use require not throw)
     * @throws IllegalArgumentException If the list size is incorrect or contains invalid cards.
     */
    fun selectStartHand(handCards: List<RegionCard>, currentPlayer: Player) {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val currentState = checkNotNull(game.currentState) { "There is no game running!" }

        require(currentState.phase == Phase.SELECT_STARTING_HAND)
        require(handCards.size == 3) { "Amount of selected hand cards must be 3." }
        require(currentPlayer.hand.containsAll(handCards)) { "Selected card(s) are not in player's hand." }

        val clonedState = currentState.clone()

        game.undoStack.add(clonedState)

        val unselectedCards = currentPlayer.hand.filter { it !in handCards }

        currentPlayer.hand.removeAll(unselectedCards)
        currentState.drawPileRegion.addAll(unselectedCards)



        rootService.gameService.endTurn()
        if (game == rootService.currentGame && game.isOnlineGame && currentPlayer.type != PlayerType.REMOTE) {
            rootService.networkService.sendSelectedStartingHand(handCards)
        }

        logger.info(
            "Player {} has selected the following handCards with IDs: {} as starting hand",
            currentPlayer.name, handCards.map { it.id })
        onAllRefreshables { refreshAfterSelectRegionCard(handCards.first()) }

    }


    /**
     * Allows the player to play a region card into the exploration field.
     *
     * @param regionCard the [RegionCard] selected by the player
     *
     * Preconditions:
     * - A game is running
     * - The game is in PLAY_HAND_CARD phase
     * - regionCard is in player's hand
     *
     * Postconditions:
     * - The region card is added into exploration field
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException if no game is running
     * @throws IllegalArgumentException if game not in PLAY_HAND_CARD phase
     * @throws IllegalArgumentException if regionCard not in player's hand
     */
    fun playRegionCard(regionCard: RegionCard) {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val currentState = checkNotNull(game.currentState) { "There is no game running!" }
        require(currentState.phase == Phase.PLAY_HAND_CARD)

        val currentPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]
        require(regionCard in currentPlayer.hand) { "Played region card was not in player's hand!" }

        val clonedState = currentState.clone()
        game.undoStack.add(clonedState)

        currentPlayer.hand.remove(regionCard)
        currentPlayer.playedRegionCards.add(regionCard)
        currentPlayer.playedRegionNr = regionCard.regionTime

        logger.info("Player {} played a region card with ID : {}", currentPlayer.name, regionCard.id)

        onAllRefreshables { refreshAfterPlayCard(regionCard) }
        rootService.gameService.endTurn()
        if (game == rootService.currentGame && game.isOnlineGame && currentPlayer.type != PlayerType.REMOTE)
            rootService.networkService.sendSelectedRegionCard(regionCard)
    }

    /**
     * Allows the player to play the selected sanctuary card.
     *
     * @param sanctuaryCard the [SanctuaryCard] selected by the player
     *
     * Preconditions:
     * - A game is running
     * - It is not the first round of the game
     * - The player has played a region card
     * - The region card on the left of the recently played card has a smaller region time
     * - sanctuaryCard is in selectableSanctuaryCards
     *
     * Postconditions:
     * - The sanctuary card is added into exploration field
     * - other sanctuary cards in player's selectable sanctuary card field will be 
     *   sent back to draw pile of sanctuary cards
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException if no game is running
     * @throws IllegalArgumentException if the game is in the first round
     * @throws IllegalArgumentException if the player has not played a region card
     */
    fun selectSanctuaryCard(sanctuaryCard: SanctuaryCard) {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val currentState = checkNotNull(game.currentState) { "There is no game running!" }

        require(currentState.phase == Phase.SELECT_CARDS) {
            "Sanctuaries can only be selected during SELECT_CARDS phase."
        }

        require(currentState.currentRound > 1) {
            "Sanctuaries cannot be played (or owned) in the first round "
        }

        val currentPlayerIndex = currentState.currentPlayer % currentState.players.size
        val currentPlayer = currentState.players[currentPlayerIndex]

        val playedRegions = currentPlayer.playedRegionCards
        require(playedRegions.size >= 2) {
            "Not enough region cards played to fulfill Sanctuary conditions"
        }

        require(currentPlayer.selectableSanctuaryCards.any { it.id == sanctuaryCard.id }) {
            "Player does not have this sanctuary card."
        }

        //save state for undo
        val clonedState = currentState.clone()
        game.undoStack.add(clonedState)

        //move card from Selectable --> played
        currentPlayer.playedSanctuaryCards.add(sanctuaryCard)
        currentPlayer.selectableSanctuaryCards.removeAll { it.id == sanctuaryCard.id }
        if (currentPlayer.selectableSanctuaryCards.isNotEmpty()) {
            currentState.drawPileSanctuary.addAll(currentPlayer.selectableSanctuaryCards)
            currentPlayer.selectableSanctuaryCards.clear()
        }

        logger.info("Player {} selected the sanctuary card with ID: {}", currentPlayer.name, sanctuaryCard.id)

        if (game == rootService.currentGame && game.isOnlineGame && currentPlayer.type != PlayerType.REMOTE) {
            val client = checkNotNull(rootService.networkService.currentClient)
            client.sanctuaryForMessage = sanctuaryCard
        }
        if (rootService.currentGame != null ) onAllRefreshables { refreshAfterSelectSanctuaryCard(sanctuaryCard) }

    }

    /**
     * Enables the current player to select a specific region card from the game field.
     *
     * @param regionCard The region card that the player wishes to select.
     *
     * Preconditions:
     * - The GameState must be `ACTIVE` (the game is running).
     * - The passed `regionCard` must be present in the current central game display.
     * - It must be the current player's turn to select a card.
     *
     * Postconditions:
     * - The `regionCard` is removed from the game field.
     * - The `regionCard` is added to the current player's hand.
     * - The `refreshAfterSelectRegionCard` refresher is called to update the UI.
     *
     * @returns This method has no return value (`Unit`).
     *
     * @throws IllegalStateException If the game is not initialized or active (optionally use require not throw)
     * @throws IllegalArgumentException If `regionCard` is not in the game field.
     */
    fun selectRegionCard(regionCard: RegionCard?) {
        val game = checkNotNull(rootService.currentGame) { "Game is not initialized yet!" }
        val currentState = checkNotNull(game.currentState) { "There is no game running!" }

        // check, this is not the last round:
        if (currentState.currentRound == 8) {
            if (game.isOnlineGame) {
                val client = checkNotNull(rootService.networkService.currentClient)
                rootService.networkService.sendOnPhaseTwo(client.sanctuaryForMessage, null)
                client.sanctuaryForMessage = null
            }
            rootService.gameService.endTurn()
            return
        }
        checkNotNull(regionCard)

        require(currentState.availableRegionCards.any { it.id == regionCard.id })
        { "Selected region card should be in game field!" }

        val clonedState = currentState.clone()
        game.undoStack.add(clonedState)

        val currentPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]
        currentState.availableRegionCards.removeAll { it.id == regionCard.id }
        currentPlayer.hand.add(regionCard)

        logger.info("Player {} selected the region card with ID: {}", currentPlayer.name, regionCard.id)

        if (game == rootService.currentGame && game.isOnlineGame && currentPlayer.type != PlayerType.REMOTE) {
            val client = checkNotNull(rootService.networkService.currentClient)

            client.regionForMessage = regionCard

            val regionCardForMessage = client.regionForMessage

            val sanctuaryCard = client.sanctuaryForMessage
            rootService.networkService.sendOnPhaseTwo(sanctuaryCard, regionCardForMessage)

            client.sanctuaryForMessage = null
        }

        onAllRefreshables { refreshAfterSelectRegionCard(regionCard) }
        rootService.gameService.endTurn()
    }

    /**
     * Allows the player to undo an action during a local game.
     *
     * Preconditions:
     * - A game is running
     * - It is not the start of the game (undoStack is not empty)
     *
     * Postconditions:
     * - Current game state is cloned into redoStack
     * - Game state is set to previous game state
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException if no game is running
     * @throws IllegalArgumentException if undoStack is empty
     */
    fun undo() {
        val game = checkNotNull(rootService.currentGame) { "There is no game running!" }
        require(game.undoStack.isNotEmpty()) { "No action is undone to redo yet!" }
        check(!game.isOnlineGame) { "Can't undo in an online game." }
        val currentStateToClone = checkNotNull(game.currentState) { "Current game state is null!" }

        val clonedState = currentStateToClone.clone()
        game.redoStack.add(clonedState)
        game.currentState = game.undoStack.removeLast()

        onAllRefreshables { refreshAfterUndo() }
    }

    /**
     * Allows the player to redo an action during a local game.
     *
     * Preconditions:
     * - A game is running
     * - Undo already occurred at least once (redoStack is not empty)
     *
     * Postconditions:
     * - Current game state is cloned into undoStack
     * - Game state is set to next game state
     *
     * @returns This method has no return value
     *
     * @throws IllegalStateException if no game is running
     * @throws IllegalArgumentException if redoStack is empty
     */
    fun redo() {
        val game = checkNotNull(rootService.currentGame) { "There is no game running!" }
        require(game.redoStack.isNotEmpty()) { "No action is undone to redo yet!" }
        check(!game.isOnlineGame) { "Can't undo in an online game." }
        val currentStateToClone = checkNotNull(game.currentState) { "Current game state is null!" }
        val clonedState = currentStateToClone.clone()
        game.undoStack.add(clonedState)
        game.currentState = game.redoStack.removeLast()

        onAllRefreshables { refreshAfterRedo() }
    }


    /**
     * loads the [RootService.currentGame] from a JSON file
     * @param saveFile the file game tries to load the GameState
     * from (set by default for testing purposes)
     * @throws IllegalArgumentException if the save file doesn't exist,
     * cannot read or is not a file.
     * @throws IllegalStateException if the game cannot load for some reason
     */
    fun loadGame(saveFile: File = File("savegame.json")) {
        val json = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }
        require(saveFile.exists()) { "Save file doesn't exist!" }
        require(saveFile.isFile()) { "Path is not a file!" }
        require(saveFile.canRead()) { "Cannot read the save file!" }

        try {
            val jsonFile = saveFile.readText()
            require(jsonFile.isNotBlank()) { "Save file is empty" }
            val loadedGame = json.decodeFromString<FarawayGame>(jsonFile)
            rootService.currentGame = loadedGame

            onAllRefreshables { refreshAfterLoadGame() }

            logger.info("Game loaded successfully from {}", saveFile.path)
        } catch (e: SerializationException) {
            throw SerializationException("Save file contains invalid JSON", e)
        }
    }

    /**
     * Saves the [RootService.currentGame] data into a JSON file at project root
     * @throws IllegalArgumentException if the file can't be written
     * @throws IllegalStateException if [RootService.currentGame] is null
     */
    fun saveGame() {
        val game = checkNotNull(rootService.currentGame) { "There is no game to save!" }
        val json = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
        val saveFile = File("savegame.json")
        if (!saveFile.exists()) {
            saveFile.createNewFile()
        }
        require(saveFile.canWrite()) { "Can't write into the save file!" }
        try {
            val jsonData = json.encodeToString<FarawayGame>(game)
            saveFile.writeText(jsonData)
        } catch (e: IOException) {
            throw IllegalStateException("Failed to save game: ${e.message}", e)
        }
    }

}
