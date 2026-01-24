package service.network

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.*
import kotlinx.serialization.json.Json
import service.*

/**
 * Service layer that realizes the necessary logic for synchronization between online games.
 * Bridges between the [NetworkClient] and other services
 *
 * @param rootService The [rootService] that provides access the overall game and other services
 */
class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * reference to the [NetworkClient]
     */
    var currentClient: NetworkClient? = null
        private set

    /**
     * current state of the connection
     * @see ConnectionState
     */
    var connectionState = ConnectionState.DISCONNECTED
        private set

    /**
     * Map to count the amount of [sendSelectedStartingHand] messages
     */
    private val messageCounter = mutableMapOf<String, List<RegionCard>>()

    /**
     *Connects the server and creates a new game session
     *
     * @param server The server address connected to
     * @param secret The secret of the server
     * @param sessionId The identifier for the session/lobby to host
     *
     * @throws IllegalStateException if already connected to a server
     */
    fun hostGame(server: String, secret: String, sessionId: String, name: String) {
        check(connectionState == ConnectionState.DISCONNECTED)
        { "Can't host a game when already connected to an other game" }

        val success = connect(server, secret, name)
        check(success) { "Couldn't connect to $server" }

        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.createGame("FarAway", sessionId, "Welcome")

        setConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }

    /**
     * Connects the server and joins the given lobby
     * @param server The server address connected to
     * @param secret The secret of the server
     * @param sessionId The identifier for the session/lobby to host
     *
     * @throws IllegalStateException if already connected to a server
     */
    fun joinGame(server: String, secret: String, sessionId: String, name: String) {
        check(connectionState == ConnectionState.DISCONNECTED)
        { "Can't host a game when already connected to an other game" }

        val success = connect(server, secret, name)
        check(success) { "Couldn't connect to $server" }

        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.joinGame(sessionId, "Happy to be here")

        setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    }

    /**
     * Connects the server and creates a [NetworkClient] when successful
     *
     * @param server The server address to connect to
     * @param secret The secret of the server
     *
     * @return true if the connection was successful
     *
     * @throws IllegalStateException if already connected to a server
     */
    private fun connect(server: String, secret: String, name: String): Boolean {
        check(connectionState == ConnectionState.DISCONNECTED)
        { "Can't host a game when already connected to an other game" }

        val newClient = NetworkClient(name, server, secret, this)
        println("client erstellt: ${newClient.playerName}")
        val success = newClient.connect()
        println("client connected: $success")
        return if (success) {
            this.currentClient = newClient
            true
        } else {
            false
        }
    }

    /**
     * Disconnects the [currentClient] from the server if it exists
     */
    fun disconnect() {
        val client = currentClient ?: return

        client.apply {
            if (sessionId != null) {
                leaveGame("Goodbye")
                println("disconnect wird aufgerufen 1")
            }
            if (isOpen) {
                disconnect()
                println("disconnect wird aufgerufen 2")
            }
        }
        currentClient = null

        setConnectionState(ConnectionState.DISCONNECTED)
    }

    /**
     * Sets up a local game using [GameService.startGame] and sends the entire gamestate to the other clients
     * using the [InitMessage]
     *
     * @param players A list of players that are in this game
     * @param playerTypes A list of all the types the players have
     * @param botDifficulties A list of all the bot difficulties
     * @param advancedHandCards Boolean if the game is in advanced mode or not
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_GUESTS]
     *
     * @see GameService.startGame
     */
    fun startHostedGame(
        players: List<String>,
        playerTypes: List<PlayerType>,
        botDifficulties: List<Int?>,
        advancedHandCards: Boolean
    ) {

        println("startHostedGame begin")

        check(connectionState == ConnectionState.WAITING_FOR_GUESTS) {
            "Tried to start Game without being in a lobby."
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        if (advancedHandCards) {
            rootService.gameService.startGame(players, botDifficulties, playerTypes, true)
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)
            val regionCombined = state.availableRegionCards + state.drawPileRegion // TODO anpassen handCARDS!
            val message = InitMessage(
                state.players.map { player -> player.name to player.hand.map { it.id } },
                state.drawPileRegion.map { it.id },
                state.drawPileSanctuary.map { it.id },
                true
            )
            client.sendGameActionMessage(message)
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            rootService.gameService.startGame(players, botDifficulties, playerTypes, false)
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)
            val regionCombined = state.availableRegionCards + state.drawPileRegion

            val message = InitMessage(
                state.players.map { player -> player.name to player.hand.map { it.id } },
                regionCombined.map { it.id },
                state.drawPileSanctuary.map { it.id },
                false
            )
            client.sendGameActionMessage(message)

            val currentPlayer = state.players[state.currentPlayer % state.players.size].name

            if (currentPlayer == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
        println("startHostedGame end")
    }

    /**
     * Sets up a local game using [InitMessage] that was received
     *
     * Bypasses the need to call [GameService.startGame]
     *
     * @param message The received [InitMessage]
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.WAITING_FOR_INIT]
     */
    internal fun startJoinedGame(message: InitMessage) {
        println("startJoinedGame begin")
        check(connectionState == ConnectionState.WAITING_FOR_INIT) {
            "Tried to start a game without being in a lobby"
        }
        val client = checkNotNull(currentClient) { "Client is null" }
        val clientType = checkNotNull(client.playerTypes) { "Client has no type assigned" }
        val clientBotDifficulty = checkNotNull(client.botDifficulty)

        val game = FarawayGame()
        val cardMapper = idToEntity()
        val state = GameState(
            currentPlayer = 0,
            currentRound = 1,
            phase = if (message.isAdvanced) Phase.SELECT_STARTING_HAND else Phase.PLAY_HAND_CARD
        )

        message.players.forEachIndexed { index, (name, cards) ->
            // select the player types of the other players according to the clientType attribute
            val playerType = clientType[index]
            val botDifficulty = clientBotDifficulty

            val player = Player(0, name, botDifficulty, playerType)

            player.hand.addAll(cards.map { cardMapper[it] as RegionCard })
            state.players.add(player)
        }

        state.drawPileRegion.clear()
        state.drawPileRegion.addAll(message.drawStack.map { cardMapper[it] as RegionCard })

        state.drawPileSanctuary.clear()
        state.drawPileSanctuary.addAll(message.sanctuaryStack.map { cardMapper[it] as SanctuaryCard })

        state.availableRegionCards.clear()
        val availableCards = state.players.size + 1
        repeat(availableCards) {
            if (state.drawPileRegion.isNotEmpty()) {
                state.availableRegionCards.add(state.drawPileRegion.removeFirst())
            }
        }

        game.currentState = state
        rootService.currentGame = game

        if (message.isAdvanced) {
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            val currentPlayer = state.players[state.currentPlayer % state.players.size].name

            if (currentPlayer == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
        println("startJoinedGame")

        onAllRefreshables { refreshAfterStartGame() }
    }


    /**
     * Sends a message that selects the Starting Hand of each player locally using [SelectedStartingHandMessage]
     *
     * @param handCards The selected handCards of the Player
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.SELECT_ADVANCED_MODE_CARDS]
     */
    fun sendSelectedStartingHand(handCards: List<RegionCard>) {
        require(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        val message = SelectedStartingHandMessage(handCards.map { it.id })

        client.sendGameActionMessage(message)
    }

    /**
     *  Chooses the Starting Hand of each Player in the local game using the received [SelectedStartingHandMessage]
     *
     *  @param message The received [SelectedStartingHandMessage]
     *  @param sender The player that send the message
     *
     *  @throws IllegalStateException if [connectionState] != [ConnectionState.SELECT_ADVANCED_MODE_CARDS]
     */
    internal fun receiveSelectedStartingHand(message: SelectedStartingHandMessage, sender: String) {
        check(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Unexpected Response. You are not in advanced mode."
        }
        val client = checkNotNull(currentClient) { "Client was null" }

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]
        val n = state.players.size - 1

        val cardMapper = idToEntity()
        val cards = message.selectedCards.map { cardMapper[it] as RegionCard }

        rootService.playerActionService.selectStartHand(cards, currentPlayer)

        messageCounter[sender] = cards

        if (cards.size >= n) {
            val currentPlayer = state.players[state.currentPlayer % state.players.size]
            if (currentPlayer.name == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
    }

    /**
     * Sends a message that sends the selected RegionCard of the currentPlayer locally
     * using [SelectedRegionCardMessage]
     *
     * @param regionCard The RegionCard the player picked
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.PLAYING_SELECT_REGION_CARD]
     */
    fun sendSelectedRegionCard(regionCard: RegionCard) {
        require(connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD) {
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) { "Client was null" }
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        val message = SelectedRegionCardMessage(regionCard.id)
        client.sendGameActionMessage(message)
        if (currentPlayer.name != client.playerName || state.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            println("[DEBUG:] ${currentPlayer.name} has connectionState PLAYING_WAITING_FOR_OPPONENT")
        } else if (state.phase == Phase.SELECT_CARDS) {
            println("[DEBUG:] ${currentPlayer.name} has connectionState PLAYING_PHASE_TWO")
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        }
    }

    /**
     *  Plays the selected card of the player in the local game using [SelectedRegionCardMessage]
     *
     *  @param message The received [SelectedRegionCardMessage]
     *
     *  @throws IllegalStateException if [connectionState] != [ConnectionState.PLAYING_WAITING_FOR_OPPONENT]
     */
    internal fun receiveSelectedRegionCard(message: SelectedRegionCardMessage) {
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            "Unexpected Message, it is not your opponents turn"
        }

        val client = checkNotNull(currentClient) { "Client was null" }
        val game = checkNotNull(rootService.currentGame) { "No game is currently running" }
        val currentState = checkNotNull(game.currentState)
        val currentPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]
        println("[DEBUG:] ${client.playerName} calls method receiveSelectedRegionCard")
        val regionCard = currentPlayer.hand.find { it.id == message.selectedCard }
        checkNotNull(regionCard)

        rootService.playerActionService.playRegionCard(regionCard)
        val nextPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]
        println("[DEBUG:] ${nextPlayer.name} is nextPlayer in receiveSelectedRegionCard")
        if (nextPlayer.name == client.playerName && currentState.phase == Phase.SELECT_CARDS) {
            println("[DEBUG]: Connection state of ${nextPlayer.name} is set to PLAYING_PHASE_TWO")
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        } else if (nextPlayer.name == client.playerName && currentState.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            println("[DEBUG]: Connection state of ${nextPlayer.name} is set to PLAYING_SELECT_REGION_CARD")
        }
    }

    /**
     *  Sends the message that phase 2 begins locally to the connected clients using [PhaseTwoMessage]
     *
     *  @param sanctuaryCard The selected SanctuaryCard. Can be null if none was chosen
     *  @param regionCard The selected RegionCard
     *
     *  @throws IllegalStateException if [connectionState] != [ConnectionState.PLAYING_PHASE_TWO]
     */
    fun sendOnPhaseTwo(sanctuaryCard: SanctuaryCard?, regionCard: RegionCard) {
        require(connectionState == ConnectionState.PLAYING_PHASE_TWO) {
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        if (sanctuaryCard != null) {
            val message = PhaseTwoMessage(sanctuaryCard.id, regionCard.id)
            client.sendGameActionMessage(message)
        } else {
            val message = PhaseTwoMessage(null, regionCard.id)
            client.sendGameActionMessage(message)
        }
        setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
    }

    /**
     * Selects the players chosen cards in local game by using [PhaseTwoMessage]
     *
     * @param message The received [PhaseTwoMessage]
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.PLAYING_WAITING_FOR_OPPONENT]
     */
    internal fun receiveOnPhaseTwo(message: PhaseTwoMessage) {
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            "Unexpected ConnectionState"
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        val cardMapper = idToEntity()

        val regionCard = cardMapper[message.selectedRegionCard] as RegionCard

        if (message.selectedSanctuaryCard != null) {
            val sanctuaryCard = cardMapper[message.selectedSanctuaryCard] as SanctuaryCard
            rootService.playerActionService.selectSanctuaryCard(sanctuaryCard)
        }
        rootService.playerActionService.selectRegionCard(regionCard)

        val nextPlayer = state.players[state.currentPlayer % state.players.size]
        if (nextPlayer.name == client.playerName && state.phase == Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        } else if (nextPlayer.name == client.playerName && state.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        }
    }

    /**
     * Sets the [connectionState] to the given value and refreshes
     *
     * @param newState The new [ConnectionState] for [connectionState]
     */
    internal fun setConnectionState(newState: ConnectionState) {
        connectionState = newState
        println("New state $newState")
        onAllRefreshables { refreshAfterConnectionStateChange(newState) }
    }

    /**
     * Notifies all Refreshables that a player has joined or Left
     */
    internal fun playerJoinedOrLeft() {
        println("Player joined or left")
        onAllRefreshables { refreshAfterPlayerAdjustment() }
    }

    /**
     * A function that remaps the card Ids to their respective cards
     */
    private fun idToEntity(): Map<Int, Card> {
        val resource = checkNotNull(javaClass.getResource("/faraway_cards_v2.json")) {
            "Could not find faraway_cards_v2.json in resources"
        }
        val jsonContent = resource.readText()

        val cardDtos = Json.decodeFromString<List<CardDTO>>(jsonContent)

        return cardDtos.associate { it.id to it.toEntity() }
    }

}