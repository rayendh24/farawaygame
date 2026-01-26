package service.network
import edu.udo.cs.sopra.ntf.InitMessage
import edu.udo.cs.sopra.ntf.PhaseTwoMessage
import edu.udo.cs.sopra.ntf.SelectedRegionCardMessage
import edu.udo.cs.sopra.ntf.SelectedStartingHandMessage
import entity.PlayerType
import entity.RegionCard
import entity.SanctuaryCard
import tools.aqua.bgw.net.client.BoardGameClient
import tools.aqua.bgw.net.client.NetworkLogging
import tools.aqua.bgw.net.common.notification.*
import tools.aqua.bgw.net.common.response.*
import tools.aqua.bgw.net.common.annotations.GameActionReceiver
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * [BoardGameClient] implementation for network communication.
 *
 * A [NetworkClient] only exists when connected to a server
 *
 * @param clientName The name of the client, given to the server
 * @param server The address of the host server
 * @param secret The secret of the host server
 * @param networkService A reference to the [NetworkService]
 */
class NetworkClient(clientName: String, server: String, secret: String,
    var networkService: NetworkService) : BoardGameClient(clientName, server, secret, NetworkLogging.INFO) {

  /**
   * Our logger for info and debugging
   */
  private val logger = LoggerFactory.getLogger(NetworkClient::class.java)

    var joinedPlayers = mutableListOf<String>()

    /**
     *Identifier of the game session. Can be null if no session was started yet.
     */
    var sessionId: String? = null
        private set

    /**
     * The name of the player. Can be null if no session was started yet
     */
    private var name: String? = playerName

    /**
     *The type of all players in a list. Can be null if no session was started yet
     */
    var playerTypes = mutableListOf<PlayerType>()


    /**
     *The difficulty of the player represented by the client. Can be null if no session was started yet
     */
    var botDifficulty: Int? = 0  // gui verändert wenn bot status geändert

    /**
     * value to store the selected SanctuaryCard for the Phase 2 Message
     */
    var sanctuaryForMessage: SanctuaryCard? = null
        internal set

    /**
     * value to store the selected RegionCard for the Phase 2 Message
     */
    var regionForMessage: RegionCard? = null
        internal set

    /**
     * Map to count the amount of sendSelectedStartingHand messages
     */
    internal val messageCounter = mutableMapOf<String, List<RegionCard>>()

    /**
     *Handle a [CreateGameResponse] sent by the server.
     *
     * Will await the guest player when its status is [CreateGameResponseStatus.SUCCESS]
     * Will disconnect and show an error when the status is anything else
     *
     * @throws IllegalStateException if the client was not expecting that response
     *
     * @see disconnectAndError
     */
    override fun onCreateGameResponse(response: CreateGameResponse) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_HOST_CONFIRMATION){
            "Unexpected CreateGameResponse"
        }

        when (response.status) {
            CreateGameResponseStatus.SUCCESS -> {
                joinedPlayers.add(this.playerName)
                if (botDifficulty != 0 ) playerTypes += PlayerType.BOT
                else playerTypes += PlayerType.LOCAL
                networkService.setConnectionState(ConnectionState.WAITING_FOR_GUESTS)
                sessionId = response.sessionID
                logger.info(
                  "CreateGameResponse SUCCESS: player {} joined, sessionId={}",
                  this.playerName,
                  sessionId
                )
            }
            else -> disconnectAndError(response.status)
        }
    }

    /**
     * Handle a [JoinGameResponse] sent by the server
     *
     * Will await the init message when its status is [CreateGameResponseStatus.SUCCESS]
     * Will disconnect and show an error when the status is anything else
     *
     * @throws IllegalStateException if the client was not expecting this response
     *
     * @see disconnectAndError
     */
    override fun onJoinGameResponse(response: JoinGameResponse) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_JOIN_CONFIRMATION){
            "Unexpected JoinGameResponse"
        }

        when (response.status){
            JoinGameResponseStatus.SUCCESS -> {
                response.opponents.forEach { player ->
                    joinedPlayers.add(player)
                    playerTypes += PlayerType.REMOTE
                    logger.info("Remote player {} joined the game", player)
                }
                joinedPlayers.add(playerName)
                if (botDifficulty != 0) playerTypes += PlayerType.BOT
                else playerTypes += PlayerType.LOCAL
                sessionId = response.sessionID
                networkService.setConnectionState(ConnectionState.WAITING_FOR_INIT)
                logger.info(
                  "JoinGameResponse SUCCESS: local player {} joined, sessionId={}, total players={}",
                  playerName,
                  sessionId,
                  joinedPlayers.size
                )
            }
            else -> {
              logger.error("JoinGameResponse received with status {}. Disconnecting.", response.status)
              disconnectAndError(response.status)
            }
        }
    }

    /**
     * Handle a [PlayerJoinedNotification] sent by the server
     *
     * Will forward this message to gui and update the lobby scene
     *
     * @throws IllegalStateException if the client was not expecting this notification
     */
    override fun onPlayerJoined(notification: PlayerJoinedNotification) {
        check(networkService.connectionState == ConnectionState.WAITING_FOR_GUESTS ||
                networkService.connectionState == ConnectionState.WAITING_FOR_INIT) {
            "Received unexpected PlayerJoinedNotification"
        }
        joinedPlayers.add(notification.sender)
        playerTypes += PlayerType.REMOTE
        logger.info("Player joined: {}. Total players now: {}", 
        notification.sender, joinedPlayers.size)
        networkService.playerJoinedOrLeft()
    }

    /**
     * Handle a [PlayerLeftNotification] sent by the server
     *
     * This will disconnect the client from the server and refresh the gui
     */
    override fun onPlayerLeft(notification: PlayerLeftNotification) {
        joinedPlayers.remove(notification.sender)
        logger.info("Player left: {}. Remaining players: {}", notification.sender, joinedPlayers.size)

        networkService.disconnect()
        networkService.playerJoinedOrLeft()
    }

    /**
     * Handle a [GameActionResponse] sent by the server
     *
     * Does nothing unless the status is not [GameActionResponseStatus.SUCCESS] then it will disconnect
     * and show an error
     *
     * @throws IllegalStateException if the client was not expecting this
     *
     * @see disconnectAndError
     */
    override fun onGameActionResponse(response: GameActionResponse) {
        check(networkService.connectionState == ConnectionState.PLAYING_WAITING_FOR_OPPONENT ||
        networkService.connectionState == ConnectionState.PLAYING_SELECT_REGION_CARD||
                networkService.connectionState == ConnectionState.PLAYING_PHASE_TWO ||
                networkService.connectionState == ConnectionState.SELECT_ADVANCED_MODE_CARDS) {
            "Unexpected GameActionResponse"
        }

        if (response.status != GameActionResponseStatus.SUCCESS){
            disconnectAndError(response.status)
            println("Error in onGameActionResponse")
        }
    }

    /**
     * Handle an [InitMessage] sent by the server
     *
     * Forwards this message to [NetworkService]
     *
     * @see NetworkService.startJoinedGame
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onInitReceived(message: InitMessage, sender: String){
      logger.info("InitMessage received from server. Advanced mode: {}", message.isAdvanced)
      networkService.startJoinedGame(message)
    }

    /**
     * Handle a [SelectedStartingHandMessage] sent by the server
     *
     * Forwards this message to [NetworkService]
     *
     * @see NetworkService.receiveSelectedStartingHand
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSelectedStartingHandCardsReceived(message: SelectedStartingHandMessage, sender: String){
      logger.info("SelectedStartingHandMessage received from {}", sender)
      networkService.receiveSelectedStartingHand(message, sender)
    }

    /**
     * Handle a [SelectedRegionCardMessage] sent by the server
     *
     * Forwards this message to [NetworkService]
     *
     * @see NetworkService.receiveSelectedRegionCard
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onSelectedRegionCardReceived(message: SelectedRegionCardMessage, sender: String){
      logger.info("SelectedRegionCardMessage received from {}", sender)
      networkService.receiveSelectedRegionCard(message)
    }

    /**
     * Handle a [PhaseTwoMessage] sent by the server
     *
     * Forwards this message to [NetworkService]
     *
     * @see NetworkService.receiveOnPhaseTwo
     */
    @Suppress("UNUSED_PARAMETER", "unused")
    @GameActionReceiver
    fun onOnPhaseTwoReceived(message: PhaseTwoMessage, sender: String){
      logger.info("PhaseTwoMessage received from {}", sender)
      networkService.receiveOnPhaseTwo(message)
    }

    /**
     * Disconnects the client from the server and shows an error
     *
     * @see NetworkService.disconnect
     */
    private fun disconnectAndError(message: Any){
        logger.error("Disconnecting due to error: {}", message)
        networkService.disconnect()
        error(message)
    }
}
