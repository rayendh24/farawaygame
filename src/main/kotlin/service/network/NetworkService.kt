package service.network
import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.*
import kotlinx.serialization.json.Json
import service.*

class NetworkService(private val rootService: RootService): AbstractRefreshingService() {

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
     *
     */
    fun hostGame(server: String, secret: String, sessionId: String) {
        check(connectionState == ConnectionState.DISCONNECTED)
        {"Can't host a game when already connected to an other game"}

        val success = connect(server, secret)
        check(success) {"Couldn't connect to $server"}

        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.createGame("Faraway", sessionId, "Welcome")

        setConnectionState(ConnectionState.WAITING_FOR_HOST_CONFIRMATION)
    }

    /**
     *
     */
    fun joinGame(server: String, secret: String, sessionId: String){
        check(connectionState == ConnectionState.DISCONNECTED)
        {"Can't host a game when already connected to an other game"}

        val success = connect(server, secret)
        check(success) { "Couldn't connect to $server"}

        setConnectionState(ConnectionState.CONNECTED)

        val client = checkNotNull(currentClient)
        client.joinGame(sessionId, "Happy to be here")

        setConnectionState(ConnectionState.WAITING_FOR_JOIN_CONFIRMATION)
    }

    /**
     *
     */
    private fun connect(server: String, secret: String): Boolean {
        check(connectionState == ConnectionState.DISCONNECTED)
        {"Can't host a game when already connected to an other game"}

        val clientName = "Client" //todo eingabe name
        val newClient = NetworkClient(clientName, server, secret, this)

        return if(newClient.connect()){
            this.currentClient = newClient
            true
        } else {
            false
        }
    }

    /**
     *
     */
    fun disconnect() {
        val client = currentClient ?: return

        client.apply {
            if (sessionId != null) {
                leaveGame("Goodbye")
            }
            if (isOpen) disconnect()
        }
        currentClient = null

        setConnectionState(ConnectionState.DISCONNECTED)
    }

    /**
     *
     */
    fun startHostedGame(players: List<String>,
                        playerTypes: List<PlayerType>,
                        botDifficulties: List<Int?>,
                        advancedHandCards: Boolean){

        check(connectionState == ConnectionState.WAITING_FOR_GUESTS) {
            "Tried to start Game without being in a lobby." }

        val client = checkNotNull(currentClient) {"Client was null"}

        if(advancedHandCards){
            rootService.gameService.startGame(players, botDifficulties, playerTypes, true)
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)

            val message = InitMessage(state.players.map {player -> player.name to player.hand.map {it.id}},
                state.drawPileRegion.map {it.id},
                state.drawPileSanctuary.map {it.id},
                true)
            client.sendGameActionMessage(message)
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            rootService.gameService.startGame(players, botDifficulties, playerTypes, false)
            val game = checkNotNull(rootService.currentGame)
            val state = checkNotNull(game.currentState)

            val message = InitMessage(state.players.map {player -> player.name to player.hand.map {it.id}},
                state.drawPileRegion.map {it.id},
                state.drawPileSanctuary.map {it.id},
                false)
            client.sendGameActionMessage(message)

            val currentPlayer = state.players[state.currentPlayer % state.players.size].name

            if (currentPlayer == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
    }

    /**
     *
     */
    fun startJoinedGame(message: InitMessage, playerTypes: List<PlayerType>,
                        botDifficulties: List<Int?>){ //maybe other parameters
        check(connectionState == ConnectionState.WAITING_FOR_INIT){
            "Tried to start a game without being in a lobby"
        }
        val client = checkNotNull(currentClient) {"Client is null"}

        rootService.gameService.startGame(message.players.map {it.first}, botDifficulties, playerTypes, message.isAdvanced)

        val game = checkNotNull(rootService.currentGame) {"There is no Game"}
        val state = checkNotNull(game.currentState) {"Gamestate is null"}

        val cardMapper = idToEntity()

        state.drawPileRegion.clear()
        state.drawPileRegion.addAll(message.drawStack.map{cardMapper[it] as RegionCard})

        state.drawPileSanctuary.clear()
        state.drawPileSanctuary.addAll(message.sanctuaryStack.map{cardMapper[it] as SanctuaryCard})

        message.players.forEach { (name, handCards) ->
            val player = state.players.find {it.name == name}
            player?.let {
                it.hand.clear()
                it.hand.addAll(handCards.map {id -> cardMapper[id] as RegionCard})
            }
        }

        state.availableRegionCards.clear()
        val availableCards = state.players.size + 1
        repeat(availableCards){
            if(state.drawPileRegion.isNotEmpty()) {
                state.availableRegionCards.add(state.drawPileRegion.removeFirst())
            }
        }

        if(message.isAdvanced){
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)
        } else {
            val currentPlayer = state.players[state.currentPlayer % state.players.size].name

            if (currentPlayer == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
    }


    /**
     *
     */
    fun sendSelectedStartingHand(handCards: List<RegionCard>){
        require(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS){
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) {"Client was null"}

        val message = SelectedStartingHandMessage(handCards.map {it.id})

        client.sendGameActionMessage(message)
    }

    /**
     *
     */
    fun receiveSelectedStartingHand(message: SelectedStartingHandMessage, sender: String){
        check(connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Unexpected Response. You are not in advanced mode."
        }
        val client = checkNotNull(currentClient) {"Client was null"}

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val n = state.players.size - 1

        val cardMapper = idToEntity()
        val cards = message.selectedCards.map {cardMapper[it] as RegionCard}

        rootService.playerActionService.selectStartHand(cards)

        messageCounter[sender] = cards

        if(cards.size >= n) {
            val currentPlayer = state.players[state.currentPlayer % state.players.size]
            if (currentPlayer.name == client.playerName) {
                setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
            } else {
                setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
            }
        }
    }

    /**
     *
     */
    fun sendSelectedRegionCard(regionCard: RegionCard){
        require(connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD){
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) {"Client was null"}
        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        val message = SelectedRegionCardMessage(regionCard.id)

        client.sendGameActionMessage(message)

        if (currentPlayer.name!=client.playerName || state.phase != Phase.SELECT_CARDS){
            setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
        } else if (state.phase == Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        }
    }

    /**
     *
     */
    fun receiveSelectedRegionCard(message: SelectedRegionCardMessage){
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT) {
            "Unexpected Message, it is not your opponents turn" }

        val client = checkNotNull(currentClient) { "Client was null"}
        val game = checkNotNull(rootService.currentGame) {"No game is currently running"}
        val currentState = checkNotNull(game.currentState)
        val currentPlayer = currentState.players[currentState.currentPlayer % currentState.players.size]

        val regionCard = currentPlayer.hand.find { it.id == message.selectedCard }
        checkNotNull(regionCard)

        rootService.playerActionService.playRegionCard(regionCard)

        if (currentPlayer.name == client.playerName && currentState.phase == Phase.SELECT_CARDS){
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        } else if (currentPlayer.name == client.playerName && currentState.phase != Phase.SELECT_CARDS){
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        }
        }

    /**
     *
     */
    fun sendOnPhaseTwo(sanctuaryCard: SanctuaryCard?, regionCard: RegionCard){
        require(connectionState == ConnectionState.PLAYING_PHASE_TWO){
            "Cant send if it is not your turn."
        }

        val client = checkNotNull(currentClient) {"Client was null"}

        if(sanctuaryCard != null) {
            val message = PhaseTwoMessage(sanctuaryCard.id, regionCard.id)
            client.sendGameActionMessage(message)
        } else{
            val message = PhaseTwoMessage(null, regionCard.id)
            client.sendGameActionMessage(message)
        }
        setConnectionState(ConnectionState.PLAYING_WAITING_FOR_OPPONENT)
    }

    /**
     *
     */
    fun receiveOnPhaseTwo(message: PhaseTwoMessage){
        require(connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT){
            "Unexpected ConnectionState"
        }

        val client = checkNotNull(currentClient) {"Client was null"}

        val game = checkNotNull(rootService.currentGame)
        val state = checkNotNull(game.currentState)
        val currentPlayer = state.players[state.currentPlayer % state.players.size]

        val cardMapper = idToEntity()

        val regionCard = cardMapper[message.selectedRegionCard] as RegionCard
        rootService.playerActionService.selectRegionCard(regionCard)

        if(message.selectedSanctuaryCard != null){
            val sanctuaryCard = cardMapper[message.selectedSanctuaryCard] as SanctuaryCard
            rootService.playerActionService.selectSanctuaryCard(sanctuaryCard)
        }


        if(currentPlayer.name == client.playerName && state.phase == Phase.SELECT_CARDS){
            setConnectionState(ConnectionState.PLAYING_PHASE_TWO)
        } else if (currentPlayer.name == client.playerName && state.phase != Phase.SELECT_CARDS) {
            setConnectionState(ConnectionState.PLAYING_SELECT_REGION_CARD)
        }
    }

    internal fun setConnectionState(newState: ConnectionState) {
        connectionState = newState
        onAllRefreshables { refreshAfterConnectionStateChange(newState) }
    }

    internal fun playerJoinedOrLeft(){
        onAllRefreshables { refreshAfterPlayerAdjustment() }
    }

    private fun idToEntity(): Map<Int, Card> {
        val resource = checkNotNull(javaClass.getResource("/faraway_cards_v2.json")) {
            "Could not find faraway_cards_v2.json in resources"
        }
        val jsonContent = resource.readText()

        val cardDtos = Json.decodeFromString<List<CardDTO>>(jsonContent)

        return cardDtos.associate { it.id to it.toEntity() }
    }

}