package game;

/**
 * the class represents a certain game piece on the game board
 * @param type - type of the piece to be created
 */
public record GamePiece(GamePiece.Type type) {
    public enum Type {
        KING,
        ATTACKER,
        DEFENDER
    }

}

