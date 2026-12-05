package game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
/**
 * Represents the game board for a game, managing the placement and movement of {@link GamePiece} instances.
 * The board is defined as a grid of positions, and it tracks the state of each game piece, whether a king,
 * defender, or attacker. The class provides methods for game piece management, including placement,
 * movement, and capture functionality.
 */
public class GameBoard {
    public final static int BOARD_SIZE = 11;
    private HashMap<Position, GamePiece> pieceMap;
    /**
     * Constructs a new game.GameBoard and initializes it with game pieces placed according to game rules.
     */
    public GameBoard() {
        pieceMap = new HashMap<Position, GamePiece>();
        initializeBoard();
    }
    /**
     * Initializes the board with all game pieces positioned according to initial game setup.
     * Places kings, defenders, and attackers in their respective starting positions.
     */
    private void initializeBoard() {
        //Initialize the 11x11 board with null values (empty tiles)
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Position pos = new Position(i, j);
                pieceMap.put(pos, null);
            }
        }
        //initializing king location according to game rules
        Position kingPos = new Position(BOARD_SIZE / 2, BOARD_SIZE / 2);
        pieceMap.put(kingPos, GamePieceFactory.getGamePiece(GamePiece.Type.KING));

        //initializing attackers start locations according to game rules
        for (int i = 0; i < BOARD_SIZE; i += 10) {
            for (int j = 3; j < 8; j++) {
                setPieceAt(new Position(i, j), GamePieceFactory.getGamePiece(GamePiece.Type.ATTACKER));
                setPieceAt(new Position(j, i), GamePieceFactory.getGamePiece(GamePiece.Type.ATTACKER));
            }
        }

        for (int i = 1; i < BOARD_SIZE - 1; i += 8 ){
            setPieceAt(new Position(i, BOARD_SIZE / 2), GamePieceFactory.getGamePiece(GamePiece.Type.ATTACKER));
            setPieceAt(new Position(BOARD_SIZE / 2, i), GamePieceFactory.getGamePiece(GamePiece.Type.ATTACKER));
        }

        //initializing defenders start locations according to game rules
        int center = BOARD_SIZE / 2;
        for (int i = center - 1; i <= center + 1; i++) {
            for (int j = center - 1; j <= center + 1; j++) {
                if (i == center && j == center) {
                    // Skip the king's position
                    continue;
                }
                setPieceAt(new Position(i, j), GamePieceFactory.getGamePiece(GamePiece.Type.DEFENDER));
            }
        }

        setPieceAt(new Position(center - 2, center), GamePieceFactory.getGamePiece(GamePiece.Type.DEFENDER));
        setPieceAt(new Position(center + 2, center), GamePieceFactory.getGamePiece(GamePiece.Type.DEFENDER));
        setPieceAt(new Position(center, center - 2), GamePieceFactory.getGamePiece(GamePiece.Type.DEFENDER));
        setPieceAt(new Position(center, center + 2), GamePieceFactory.getGamePiece(GamePiece.Type.DEFENDER));
    }

    //region basicMethods
    /**
     * Retrieves the map of game pieces on the board.
     *
     * @return A map of positions to game pieces currently on the board.
     */
    public HashMap<Position, GamePiece> getPieceMap()
    {
        return this.pieceMap;
    }
    /**
     * Sets the map of game pieces.
     *
     * @param map The map of positions to game pieces.
     */
    public void setPieceMap(HashMap<Position,GamePiece> map)
    {
        this.pieceMap = map;
    }
    /**
     * Checks if a position on the board is empty (no game piece).
     *
     * @param pos The position to check.
     * @return true if the position is empty , false otherwise.
     */
    public boolean isPosEmpty(Position pos) {
        return !pieceMap.containsKey(pos);
    }
    /**
     * Retrieves the game piece at a specific position on the board.
     *
     * @param pos The position to check.
     * @return The game piece at the specified position, or null if the position is empty.
     */
    public GamePiece getPieceAt(Position pos) {
        if (checkOutOfBorder(pos))
            return null;
        return pieceMap.get(pos);
    }
    /**
     * Places a game piece at a specified position on the board.
     *
     * @param pos The position where the game piece will be placed.
     * @param piece The game piece to place.
     */
    public void setPieceAt(Position pos, GamePiece piece) {
        pieceMap.put(pos, piece);
    }
    /**
     * Checks if a given position is the middle of the board.
     *
     * @param pos The position to check.
     * @return true if the position is the middle of the board; false otherwise.
     */
    public boolean checkOutOfBorder(Position pos) {
        return pos.getRow() > BOARD_SIZE - 1 || pos.getCol() > BOARD_SIZE - 1
                || pos.getRow()<0 || pos.getCol()<0;
    }

    public boolean isMiddle(Position pos) {
        return pos.getRow() == BOARD_SIZE / 2 && pos.getCol() == BOARD_SIZE / 2;
    }
    /**
     * Checks if a given position is one of the four corners of the board.
     *
     * @param pos The position to check.
     * @return true if the position is a corner , false otherwise.
     */
    public boolean isCorner(Position pos) {
        return (pos.getRow() == 0 || pos.getRow() == GameBoard.BOARD_SIZE - 1) &&
                (pos.getCol() == 0 || pos.getCol() == GameBoard.BOARD_SIZE - 1);
    }
    /**
     * Returns a list of all corner positions on the board.
     *
     * @return A list of positions representing the corners of the board.
     */
    public static List<Position> getCorners()
    {
        List<Position>corners = new ArrayList<>();
        corners.add(new Position(0,0));
        corners.add(new Position(0,GameBoard.BOARD_SIZE-1));
        corners.add(new Position(GameBoard.BOARD_SIZE-1 , 0));
        corners.add(new Position(GameBoard.BOARD_SIZE-1,GameBoard.BOARD_SIZE-1));
        return corners;
    }
    /**
     * Checks if a given position is considered a restricted area (either a corner or the middle).
     *
     * @param pos The position to check.
     * @return true if the position is restricted , false otherwise.
     */
    public boolean isRestrictedArea(Position pos) {
            return isMiddle(pos) || isCorner(pos);
    }
    /**
     * Captures a game piece at a specified position, removing it from the board and decrementing the
     * count of the respective piece type.
     *
     * @param pos The position of the piece to capture.
     * @return The game piece that was captured, or null if the position was empty.
     */
    public GamePiece capture(Position pos)
    {
        GamePiece captured = pieceMap.get(pos);
        setPieceAt(pos, null);
        GamePieceFactory.returnGamePiece(captured);
        return captured;
    }
    /**
     * Reverses a capture, placing a previously captured game piece back on the board and incrementing
     * the count of the respective piece type.
     *
     * @param pos The position to restore the piece to.
     * @param piece The game piece to place back on the board.
     */
    public void undoCapture(Position pos , GamePiece piece)
    {
        setPieceAt(pos,piece);
        GamePieceFactory.getPieceBack(piece);
    }
    /**
     * Moves a game piece from one position to another on the board.
     *
     * @param posFrom The starting position of the game piece.
     * @param posTo The destination position of the game piece.
     */
    public void move(Position posFrom , Position posTo)
    {
        if (!posFrom.equals(posTo))
        {
            setPieceAt(posTo, pieceMap.get(posFrom) );
            setPieceAt(posFrom,null);
        }
    }
    //endregion
    /**
     * Determines valid moves for a game piece located at a specified position.
     *
     * @param pos The position of the game piece to evaluate.
     * @return A list of valid positions to which the game piece can move.
     */
    public List<Position> validMovesForPiece(Position pos)
    {
        List<Position> validMoves = new ArrayList<>();
        validMoves.addAll(checkDirection(pos, -1, 0)); // Up
        validMoves.addAll(checkDirection(pos, 1, 0));  // Down
        validMoves.addAll(checkDirection(pos, 0, -1)); // Left
        validMoves.addAll(checkDirection(pos, 0, 1));  // Right
        return validMoves;
    }
    /**
     * Helper method to check valid moves in a specified direction from a given position.
     *
     * @param pos The starting position.
     * @param rowIncrement The row increment (vertical direction).
     * @param colIncrement The column increment (horizontal direction).
     * @return A list of valid positions for movement in the specified direction.
     */
    private List<Position> checkDirection(Position pos,int rowIncrement, int colIncrement)
    {
        List<Position> moves = new ArrayList<>();
        Position temp = pos.clone();
        GamePiece piece = pieceMap.get(pos);
        boolean stillValid=true , addPos;
        while (stillValid) {
            temp.setRow(temp.getRow()+rowIncrement);
            temp.setCol(temp.getCol()+colIncrement);

            // Check if the new position is within the bounds of the board
            // For non-king pieces, they can't move to or through the corners but can move through the middle
            // Check that the position is not occupied
            stillValid = !checkOutOfBorder(temp)
                    && !(piece.type()!= GamePiece.Type.KING
                    && isRestrictedArea(temp) && !isMiddle(temp))
                    && pieceMap.get(temp)==null ;
            addPos = !isMiddle(temp) || piece.type()== GamePiece.Type.KING;
            if (stillValid && addPos)
                moves.add(temp.clone());
        }
        return moves;
    }
}
