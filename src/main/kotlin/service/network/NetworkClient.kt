package service.network
import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.PlayerType
import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.client.NetworkLogging
import tools.aqua.bgw.net.common.notification.*
import tools.aqua.bgw.net.common.response.*
import tools.aqua.bgw.net.common.annotations.GameActionReceiver

class NetworkClient(clientName: String, server: String, secret: String,
    var networkService: NetworkService) : BoardGameClient(clientName, server, secret, NetworkLogging.INFO) {

    /**
     *
     */
    var sessionId: String? = null
        private set

    /**
     *
     */
    private var name: String = playerName

    lateinit var playerTypes: List<PlayerType>
    lateinit var botDifficulties: List<Int?>

    /**
     *
     */
    override fun onCreateGameResponse(response: CreateGameResponse) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_HOST_CONFIRMATION){
            "Unexpected CreateGameResponse"
        }

        when (response.status) {
            CreateGameResponseStatus.SUCCESS -> {
                networkService.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
                sessionId = response.sessionID
            }
            else -> disconnectAndError(response.status)
        }
    }

    /**
     *
     */
    override fun onJoinGameResponse(response: JoinGameResponse) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_JOIN_CONFIRMATION){
            "Unexpected JoinGameResponse"
        }

        when (response.status){
            JoinGameResponseStatus.SUCCESS -> {
                name = response.opponents[0] //ist die 0 richtig wenn wir bis zu 6 spieler haben?
                sessionId = response.sessionID
                networkService.setConnectionState(ConnectionState.WAITING_FOR_INIT)
            }
            else -> disconnectAndError(response.status)
        }
    }

    /**
     *
     */
    override fun onPlayerJoined(notification: PlayerJoinedNotification) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_GUESTS ||
                networkService.connectionState == ConnectionState.WAITING_FOR_INIT) {
            "Received unexpected PlayerJoinedNotification"
        }

        networkService.playerJoinedOrLeft()
    }

    /**
     *
     */
    override fun onPlayerLeft(notification: PlayerLeftNotification) {
        networkService.disconnect()
        networkService.playerJoinedOrLeft()
    }

    /**
     *
     */
    override fun onGameActionResponse(response: GameActionResponse) {
        check(networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT ||
        networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD) { //phase 2 auch?
            "Unexpected GameActionResponse"
        }

        if (response.status != GameActionResponseStatus.SUCCESS){
            disconnectAndError(response.status)
        }
    }

    /**
     *
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onInitReceived(message: InitMessage, sender: String){
        networkService.startJoinedGame(message, playerTypes, botDifficulties)
    }

    /**
     *
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSelectedStartingHandCardsReceived(message: SelectedStartingHandMessage){
        networkService.receiveSelectedStartingHand(message)
    }

    /**
     *
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSelectedRegionCardReceived(message: SelectedRegionCardMessage){
        networkService.receiveSelectedRegionCard(message)
    }

    /**
     *
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onOnPhaseTwoReceived(message: PhaseTwoMessage){
        networkService.receiveOnPhaseTwo(message)
    }

    /**
     *
     */
    private fun disconnectAndError(message: Any){
        networkService.disconnect()
        error(message)
    }
}