package service.network

import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.*
import kotlinx.serialization.json.Json
import service.*
import org.slf4j.LoggerFactory

/**
 * Service layer that realizes the necessary logic for synchronization between online games.
 * Bridges between the [NetworkClient] and other services
 *
 * @param rootService The [rootService] that provides access the overall game and other services
 */
class NetworkService(private val rootService: RootService) : AbstractRefreshingService() {
    /**
     * Our logger for info and debugging
     */
    private val logger = LoggerFactory.getLogger(NetworkService::class.java)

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
     *Connects the server and creates a new game session
     *
     * @param server The server address connected to
     * @param secret The secret of the server
     * @param sessionId The identifier for the session/lobby to host
     *
     * @throws IllegalStateException if already connected to a server
     */
    fun hostGame(server: String, secret: String, sessionId: String, name: String) {
        logger.info(
            "hostGame called: server={}, sessionId={}, player={}",
            server,
            sessionId,
            name
        )
        check(connectionState == ConnectionState.DISCONNECTED)
        { "Can't host a game when already connected to an other game" }

        val success = connect(server, secret, name)
        check(success) { "Couldn't connect to $server" }
        logger.info("Connected to hosted server {}", server)
        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.createGame("FarAway", sessionId, "Welcome")
        logger.info("Created game 'FarAway' with sessionId {}", sessionId)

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
        logger.info(
            "joinGame called: server={}, sessionId={}, player={}",
            server,
            sessionId,
            name
        )
        check(connectionState == ConnectionState.DISCONNECTED)
        { "Can't host a game when already connected to an other game" }

        val success = connect(server, secret, name)
        check(success) { "Couldn't connect to $server" }
        logger.info("Connected to server {}", server)

        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.joinGame(sessionId, "Happy to be here")
        logger.info("Joined game with sessionId {}", sessionId)

        setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
        logger.debug("Connection state updated: {}", ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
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
        logger.debug("NetworkClient created: {}", newClient.playerName)

        val success = newClient.connect()
        logger.debug("NetworkClient connected: {}", success)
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
        val client = currentClient
        if (client == null) {
            logger.info("disconnect called, but no client exists")
            return
        }

        logger.info("Disconnecting client {}", client.playerName)
        client.apply {
            if (sessionId != null) {
                leaveGame("Goodbye")
                logger.info("Client {} left game session {}", playerName, sessionId)
            }
            if (isOpen) {
                disconnect()
                logger.debug("Client {} low-level disconnect called", playerName)
            }
        }
        currentClient = null

        setConnectionState(ConnectionState.DISCONNECTED)
        logger.info("Client disconnected, connection state set to DISCONNECTED")
    }

    /**
     * Sets up a local game using [GameService.startGame] and sends the entire Game State to the other clients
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

        logger.info(
            "startHostedGame called: players={}, types={}, advanced={}",
            players,
            playerTypes,
            advancedHandCards
        )

        check(connectionState == ConnectionState.WAITING_FOR_GUESTS) {
            "Tried to start Game without being in a lobby."
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        if (advancedHandCards) {
            rootService.gameService.startGame(players, botDifficulties, playerTypes, true)
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)
            val regionCombined = state.availableRegionCards + state.drawPileRegion
            val message = InitMessage(
                state.players.map { player -> player.name to player.hand.map { it.id } },
                regionCombined.map { it.id },
                state.drawPileSanctuary.map { it.id },
                true
            )
            client.sendGameActionMessage(message)
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
            logger.info(
                "Advanced mode game started; state set to {}",
                ConnectionState.SELECT_ADVANCED_MODE_CARDS
            )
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
            logger.info(
                "Normal mode hosted game started; currentPlayer={}, connectionState={}",
                currentPlayer,
                connectionState
            )
        }
        logger.debug("startHostedGame finished")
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
        logger.info(
            "startJoinedGame called: isAdvanced={}, players={}",
            message.isAdvanced,
            message.players.map { it.first }
        )
        check(connectionState == ConnectionState.WAITING_FOR_INIT) {
            "Tried to start a game without being in a lobby"
        }
        val client = checkNotNull(currentClient) { "Client is null" }
        val clientType = client.playerTypes
        val clientBotDifficulty = client.botDifficulty

        val game = FarawayGame()
        val cardMapper = idToEntity()
        val state = GameState(
            currentPlayer = 0,
            currentRound = 1,
            phase = if (message.isAdvanced) Phase.SELECT_STARTING_HAND else Phase.PLAY_HAND_CARD
        )
        message.players.forEachIndexed { index, (name, cards) ->
            // select the player types of the other players according to the clientType attribute
            val playerIndex = client.joinedPlayers.indexOf(name)
            var playerType = clientType[playerIndex]
            if (name == client.playerName) playerType = client.playerTypes[playerIndex]
            val player = Player(0, name, clientBotDifficulty, playerType)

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
            logger.info(
                "Advanced mode in Joined game started; state set to {}",
                ConnectionState.SELECT_ADVANCED_MODE_CARDS
            )
        } else {
            val currentPlayer = state.players[state.currentPlayer % state.players.size].name

            if (currentPlayer == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
            logger.info(
                "Normal mode game started; currentPlayer={}, connectionState={}",
                currentPlayer,
                connectionState
            )
        }
        logger.debug("startJoinedGame")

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
        logger.info(
            "sendSelectedStartingHand called: {} cards selected",
            handCards.size
        )
        require(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        val message = SelectedStartingHandMessage(handCards.map { it.id })
        logger.debug("Sending SelectedStartingMessage with card IDs: {}", handCards.map { it.id })

        client.sendGameActionMessage(message)
        logger.info("Selected starting hand sent to server")

        updateAfterSelectHand()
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
        logger.info(
            "receiveSelectedStartingHand called from sender={}, {} cards received",
            sender,
            message.selectedCards.size
        )
        check(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Unexpected Response. You are not in advanced mode."
        }

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val actualPlayer = state.players.find { it.name == sender }
        checkNotNull(actualPlayer)

        val cards = message.selectedCards.mapNotNull { id -> actualPlayer.hand.find { it.id == id } }

        logger.debug("Mapped selected cards: {}", cards.map { it.id })

        rootService.playerActionService.selectStartHand(cards, actualPlayer)

        logger.info(
            "Selected starting hand from {} applied to player {}",
            sender,
            actualPlayer.name
        )

        updateAfterSelectHand()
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
        setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        logger.debug("Connection state set to PLAYING_WAITING_FOR_OPPONENT")

        val client = checkNotNull(currentClient) { "Client was null" }
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        val message = SelectedRegionCardMessage(regionCard.id)
        logger.debug(
            "Sending SelectedRegionCardMessage for player={} with cardId={}",
            currentPlayer.name,
            regionCard.id
        )
        client.sendGameActionMessage(message)

        if (state.phase == Phase.SELECT_CARDS && currentPlayer.name == client.playerName) {
            logger.debug(
                "Player {} is in SELECT_CARDS phase; updating connectionState to PLAYING_PHASE_TWO",
                currentPlayer.name
            )
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)

            logger.info(
                "Connection state updated to PLAYING_PHASE_TWO for player {}",
                currentPlayer.name
            )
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
        logger.info(
            "receiveSelectedRegionCard called: from opponent, cardId={}",
            message.selectedCard
        )

        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            "Unexpected Message, it is not your opponents turn"
        }

        val client = checkNotNull(currentClient) { "Client was null" }
        val game = checkNotNull(rootService.currentGame) { "No game is currently running" }
        val currentState = checkNotNull(game.currentState)
        val currentPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]

        logger.debug(
            "Current player {} is playing the selected region card",
            currentPlayer.name
        )

        val regionCard = currentPlayer.hand.find { it.id == message.selectedCard }
        checkNotNull(regionCard)

        rootService.playerActionService.playRegionCard(regionCard)
        val nextPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]
        logger.debug("Next player is {}", nextPlayer.name)

        if (nextPlayer.name == client.playerName && currentState.phase == Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
            logger.info(
                "Connection state of player {} set to PLAYING_PHASE_TWO",
                nextPlayer.name
            )
        } else if (nextPlayer.name == client.playerName && currentState.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            logger.info(
                "Connection state of player {} set to PLAYING_SELECT_REGION_CARD",
                nextPlayer.name
            )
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
    fun sendOnPhaseTwo(sanctuaryCard: SanctuaryCard?, regionCard: RegionCard?) {
        logger.info(
            "sendOnPhaseTwo called by player={}, sanctuaryCardId={}, regionCardId={}",
            currentClient?.playerName,
            sanctuaryCard?.id,
            regionCard?.id
        )

        val client = checkNotNull(currentClient) { "Client was null" }
//        if (regionCard == null) {
//            val message = PhaseTwoMessage(null, null)
//            client.sendGameActionMessage(message)
//            client.sanctuaryForMessage = null
//        }

        require(connectionState == ConnectionState.PLAYING_PHASE_TWO) {
            "It is not Phase Two."
        }




        if (sanctuaryCard != null) {
            if (regionCard == null) {
                val message = PhaseTwoMessage(sanctuaryCard.id, null)
                client.sendGameActionMessage(message)
            } else {
                val message = PhaseTwoMessage(sanctuaryCard.id, regionCard.id)
                client.sendGameActionMessage(message)
            }
            client.sanctuaryForMessage = null
        } else if (regionCard != null) {
            val message = PhaseTwoMessage(null, regionCard.id)
            client.sendGameActionMessage(message)
        } else {

            val message = PhaseTwoMessage(null, null)
            client.sendGameActionMessage(message)

            logger.debug(
                "Sending PhaseTwoMessage: sanctuaryCardId={}, regionCardId={}",
                null,
                null
            )
        }
        setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        logger.info(
            "Connection state updated to PLAYING_WAITING_FOR_OPPONENT for player {}",
            client.playerName
        )
    }

    /**
     * Selects the players chosen cards in local game by using [PhaseTwoMessage]
     *
     * @param message The received [PhaseTwoMessage]
     *
     * @throws IllegalStateException if [connectionState] != [ConnectionState.PLAYING_WAITING_FOR_OPPONENT]
     */
    internal fun receiveOnPhaseTwo(message: PhaseTwoMessage) {
        logger.info(
            "receiveOnPhaseTwo called: selectedSanctuaryCardId={}, selectedRegionCardId={}",
            message.selectedSanctuaryCard,
            message.selectedRegionCard
        )
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            "Unexpected ConnectionState"
        }

        val client = checkNotNull(currentClient) { "Client was null" }

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)

        val cardMapper = idToEntity()

        if (message.selectedSanctuaryCard != null) {
            val sanctuaryCard = cardMapper[message.selectedSanctuaryCard] as SanctuaryCard
            rootService.playerActionService.selectSanctuaryCard(sanctuaryCard)
        }

        if (message.selectedRegionCard != null) {
            val regionCard = cardMapper[message.selectedRegionCard] as RegionCard
            rootService.playerActionService.selectRegionCard(regionCard)
        } else {
            rootService.gameService.endTurn()
        }

        if (rootService.currentGame == null) {
            client.disconnect()
            setConnectionState(ConnectionState.DISCONNECTED)
            return
        }

        val nextPlayer = state.players[state.currentPlayer % state.players.size]
        if (nextPlayer.name == client.playerName && state.phase == Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
            logger.info("Connection state set to PLAYING_PHASE_TWO for player {}", nextPlayer.name)
        } else if (nextPlayer.name == client.playerName && state.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            logger.info("Connection state set to PLAYING_SELECT_REGION_CARD for player {}", nextPlayer.name)
        }
    }

    /**
     * Sets the [connectionState] to the given value and refreshes
     *
     * @param newState The new [ConnectionState] for [connectionState]
     */
    internal fun setConnectionState(newState: ConnectionState) {
        connectionState = newState
        logger.info("Connection state changed to {}", newState)
        onAllRefreshables { refreshAfterConnectionStateChange(newState) }
    }

    /**
     * Notifies all Refreshables that a player has joined or Left
     */
    internal fun playerJoinedOrLeft() {
        logger.info("A player joined or left the game")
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

    private fun updateAfterSelectHand() {
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val client = checkNotNull(currentClient)

        val allPlayers = state.players.all { it.hand.size == 3 }

        if (allPlayers) {
            val currentPlayer = state.players[state.currentPlayer % state.players.size]

            if (client.playerName == currentPlayer.name) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
    }

}
