package game;

/**
 * A singleton object for representing the current player that should make a move
 in each time frame during the game is running
 */
public class Player {
    public enum PlayerType {
        ATTACKER, DEFENDER
    }

    private static final Player instance = new Player();
    private PlayerType playerType;

    /**
     * private constructor of the player object - only for use by the class itself
     */
    private Player() {
        this.playerType = PlayerType.DEFENDER; // Default to Defender
    }

    /**
     * method for getting the instance of the singleton player object
     * @return - the instance object
     */
    public static Player getInstance() {
        return instance;
    }

    public synchronized PlayerType getPlayerType() {
        return playerType;
    }

    public synchronized void setPlayerType(PlayerType playerType) {
        this.playerType = playerType;
    }

    /**
     * method for changing the turn in game to the other player
     */
    public synchronized void changeTurn() {
        this.playerType = (this.playerType == PlayerType.DEFENDER) ? PlayerType.ATTACKER : PlayerType.DEFENDER;
    }
}