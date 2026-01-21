package service
import service.network.*
import entity.*

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable {

    /**
     * Refreshes the GUI and all game components once after the game is initialized.
     */
    fun refreshAfterStartGame() {}

    /**
     * Refreshes the GUI and its components relating to ending the player's turn, such as the hand cards.
     */
    fun refreshAfterEndTurn() {}

    /**
     * Refreshes the GUI and its components relating to ending the phase.
     *
     * @param phase The phase that is about to end.
     */
    fun refreshAfterEndPhase(phase: Phase) {}

    /**
     * Refreshes the GUI and its components relating to ending the game and showing the new game scene.
     *
     * @param winner The player that gained the most points and won the game.
     */
    fun refreshAfterEndGame(playersWithScores : MutableList<Pair<Player,List<Int>>>) {}

    /**
     * Refreshes the GUI and its components relating to playing the card that the player chose and shows the change in the GUI.
     */
    fun refreshAfterPlayCard(regionCard: RegionCard) {}

    /**
     * Updates the view after a player has taken a card from the field.
     *
     * @param regionCard The card that the player just selected.
     */
    fun refreshAfterSelectRegionCard(regionCard: RegionCard) {}

    /**
     * Updates the view after the player has selected a sanctuary.
     * You then see the new card lying face-up with this player.
     *
     * @param sanctuaryCard The sanctuary that the player just selected.
     */
    fun refreshAfterSelectSanctuaryCard(sanctuaryCard: SanctuaryCard) {}

    /**
     * Resets the view, i.e. after a step has been undone.
     * Everything on the screen looks exactly as it did before the last action.
     */
    fun refreshAfterUndo() {}

    /**
     * Restores the view after a step has been repeated (Redo).
     */
    fun refreshAfterRedo() {}

    /**
     * Rebuilds the view completely after a saved game has been loaded.
     * Everything becomes exactly as it was when saved.
     */
    fun refreshAfterLoadGame() {}

    /**
     * Resets the view after adding, deleting or editing a player.
     */
    fun refreshAfterPlayerAdjustment() {}

    /**
     * Resets the view after Connecting to a network game
     */
    fun refreshAfterConnectionStateChange(newState: ConnectionState) {}
}
