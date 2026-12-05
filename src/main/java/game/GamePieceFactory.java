package game;

import game.GamePiece;

/**
 * A factory class for creating and managing {@link GamePiece} objects.
 * It tracks the number of game pieces created for each type (defenders and attackers),
 * and provides methods for creating, returning, and managing the lifecycle of these game pieces.
 */
public class GamePieceFactory {

    /**
     * The count of defender pieces currently in play.
     */
    public static int defenderCount = 0;

    /**
     * The count of attacker pieces currently in play.
     */
    public static int attackerCount = 0;

    /**
     * Creates a game piece of the specified type and updates the count of either
     * defenders or attackers based on the type.
     *
     * @param type - The type of the game piece to create, either KING, DEFENDER, or one of the attacker types.
     * @return A new {@link GamePiece} object of the specified type.
     */
    public static GamePiece getGamePiece(GamePiece.Type type) {
        if (type == GamePiece.Type.KING || type == GamePiece.Type.DEFENDER)
            defenderCount++;
        else
            attackerCount++;
        return new GamePiece(type);
    }

    /**
     * Returns a game piece, decrementing the appropriate counter based on the game piece's type.
     *
     * @param piece The {@link GamePiece} to be returned.
     */
    public static void returnGamePiece(GamePiece piece) {
        if (piece.type() == GamePiece.Type.KING || piece.type() == GamePiece.Type.DEFENDER)
            defenderCount--;
        else
            attackerCount--;
    }

    /**
     * Resets the counters for both defenders and attackers to zero.
     */
    public static void returnAllPieces() {
        defenderCount = 0;
        attackerCount = 0;
    }

    /**
     * Simulates getting a game piece back to board without creating a new instance
       (one that was returned to the factory before) , effectively incrementing the count of the respective type of the game piece.
     * @param piece The {@link GamePiece} that is being retrieved.
     */
    public static void getPieceBack(GamePiece piece) {
        if (piece.type() == GamePiece.Type.KING || piece.type() == GamePiece.Type.DEFENDER)
            defenderCount++;
        else
            attackerCount++;
    }
}
