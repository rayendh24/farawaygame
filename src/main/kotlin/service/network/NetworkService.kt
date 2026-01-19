package service.network
import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.*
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

        val clientName = "Client"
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

            // val message = InitMessage() //todo fix the message
            //client.sendGameActionMessage(message)
            setConnectionState(ConnectionState.SELECT_ADVANCED_MODE_CARDS)

        } else {
            rootService.gameService.startGame(players, botDifficulties, playerTypes, false)
            val game = checkNotNull(rootService.currentGame)

            // val message = InitMessage() //todo fix the message
            //client.sendGameActionMessage(message)

            //todo if statement: my turn, others turn
        }
    }

    /**
     *
     */
    fun startJoinedGame(message: InitMessage){ //maybe other parameters
        check(connectionState == ConnectionState.WAITING_FOR_INIT){
            "Tried to start a game without being in a lobby"
        }

        val client = checkNotNull(currentClient) {"Client is null"}
        //todo receive message an reconstruct game
    }

    //gebraucht? nirgendswo in der state machine zu sehen
    /**
     *
     */
    fun sendSelectedStartingHand(){
        //
    }

    /**
     *
     */
    fun receiveSelectedStartingHand(message: SelectedStartingHandMessage){
        //
    }

    /**
     *
     */
    fun sendSelectedRegionCard(){
        //
    }

    /**
     *
     */
    fun receiveSelectedRegionCard(message: SelectedRegionCardMessage){
        //
    }

    /**
     *
     */
    fun sendOnPhaseTwo(){
    }

    /**
     *
     */
    fun receiveOnPhaseTwo(message: PhaseTwoMessage){
        //
    }

    internal fun setConnectionState(newState: ConnectionState) {
        connectionState = newState
        onAllRefreshables { refreshAfterConnectionStateChange(newState) }
    }

    internal fun playerJoinedOrLeft(){
        onAllRefreshables { `refreshAfterPlayerAdjustment(){}`() }
    }

}