package service.network

/**
 * Enum to differentiate between the different states a client can be in.
 * Usage in [NetworkService] and [NetworkClient]
 */
enum class ConnectionState {

    /**
     * Initial state. No connection is active and not [NetworkClient] exists
     */
    DISCONNECTED,

    /**
     * The current [NetworkClient] is connected to a server but no game was created, hosted or joined yet
     */
    CONNECTED,

    /**
     * The current [NetworkClient] is connected and trying to create a lobby.
     * Waiting for a response from the server
     */
    WAITING_FOR_HOST_CONFIRMATION,

    /**
     * The current [NetworkClient] is connected and trying to join a lobby.
     * Waiting for a response from the Server
     */
    WAITING_FOR_JOIN_CONFIRMATION,

    /**
     * The current [NetworkClient] is connected and has created a lobby but has not started the game yet
     */
    WAITING_FOR_GUESTS,

    /**
     * The current [NetworkClient] is connected and has joined a lobby but the game has not started yet
     */
    WAITING_FOR_INIT,

    /**
     * The current [NetworkClient] is connected, is an active game and
     * has to choose his hand cards in advanced mode
     */
    SELECT_ADVANCED_MODE_CARDS,

    /**
     * The current [NetworkClient] is connected, is an active game and is awaited to play a regionCard
     */
    PLAYING_SELECT_REGION_CARD,

    /**
     * The current [NetworkClient] is connected, is an active game and is waiting for the opponent to take turn
     */
    PLAYING_WAITING_FOR_OPPONENT,

    /**
     * The current [NetworkClient] is connected, is an active game and is selecting one Region
     * and up to one Sanctuary Card
     */
    PLAYING_PHASE_TWO
}