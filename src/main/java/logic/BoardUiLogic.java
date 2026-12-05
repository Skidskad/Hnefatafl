package logic;

import game.*;
import logic.BotLogic;
import logic.Move;

import java.util.*;

public class BoardUiLogic {
    public static GameBoard gameBoard;
    public static Player player;
    public static String statusIndicator;

    public static String statusColor;
    public static boolean gameOnGoing;

    public static void initialize() {
        gameBoard = new GameBoard();
        player = Player.getInstance();
        player.setPlayerType(Player.PlayerType.DEFENDER);
        statusIndicator = "DEFENDER'S TURN";
        statusColor = "#001aff";
        gameOnGoing = true;
    }

    public static Set<Position> getBoardPositions() {
        return gameBoard.getPieceMap().keySet();
    }

    /**
     * Determines the appropriate background image for a button in a position based on the
     * type of game piece present.
     *
     * @param pos The position to check for a background image.
     * @return A string representing the filename of the background image.
     */
    public static String getLogicalBackground(Position pos) {
        GamePiece piece = gameBoard.getPieceAt(pos);
        if (piece != null) {
            return switch (piece.type()) {
                case KING -> "KingImage.jpg";
                case DEFENDER -> "DefenderImage.jpg";
                case ATTACKER -> "AttackerImage.jpg";
            };
        }
        return "emptyTile.jpg";
    }

    /**
     * calls for the game.GameBoard method that calculates the validMoves of a certain position.
     *
     * @param pos The position of the game piece.
     * @return A list of valid positions to which the game piece can move.
     */
    public static List<Position> getValidMoves(Position pos) {
        return gameBoard.validMovesForPiece(pos);
    }

    /**
     * Restarts the game by resetting the game board, player types, and game status.
     */
    public static void restart() {
        GamePieceFactory.returnAllPieces();
        initialize();
    }

    /**
     * Validates the first click in the game based on the current player's type
     * and the game piece at the clicked position.
     *
     * @param pos The position clicked.
     * @return true if the position of the click is valid according to the game rules
     * (contains a {@link GamePiece} fitting the current active player), false otherwise.
     */
    public static boolean firstClickValid(Position pos) {
        GamePiece piece = gameBoard.getPieceAt(pos);
        if (piece != null) {
            return switch (player.getPlayerType()) {
                case ATTACKER -> piece.type() == GamePiece.Type.ATTACKER;
                case DEFENDER -> piece.type() == GamePiece.Type.DEFENDER
                        || piece.type() == GamePiece.Type.KING;
            };
        }
        return false;
    }

    /**
     * Validates the second click based on the list of valid moves determined from
     * the first click.
     *
     * @param pos        The position clicked.
     * @param validMoves List of positions that are valid moves from the first clicked position.
     * @return true if the second click is a valid move , false otherwise.
     */
    public static boolean secondClickValid(Position pos, List<Position> validMoves) {
        return validMoves.contains(pos);
    }

    /**
     * Simulates a bot action based on the current game state , calculates all
     * the bots possible moves and the positions of the player's pieces and sends
     * all the data to a move choosing method in logic.BotLogic to choose the best move based
     * on it , the method then calls handleMove to handle the chosen move.
     *
     * @return A {@link Move} object representing the move chosen by the bot.
     */
    public static Move doBotAction() {
        HashMap<Position, List<Position>> botPossibilities = new HashMap<Position, List<Position>>();
        ArrayList<Position> playerPiecesPoses = new ArrayList<Position>();
        List<Position> validMoves;
        AbstractMap.SimpleEntry<Position, Position> decidedMove;
        for (Map.Entry<Position, GamePiece> entry : gameBoard.getPieceMap().entrySet())
            if (entry.getValue() != null) {
                if (entry.getValue().type() == GamePiece.Type.DEFENDER
                        || entry.getValue().type() == GamePiece.Type.KING) {
                    validMoves = getValidMoves(entry.getKey());
                    if (!validMoves.isEmpty())
                        botPossibilities.put(entry.getKey(), validMoves);
                } else
                    playerPiecesPoses.add(entry.getKey());
            }
        decidedMove = BotLogic.chooseMove(botPossibilities, playerPiecesPoses);
        if (decidedMove == null)
        {
            botLose();
            return null;
        }
        return handelMove(decidedMove.getKey(), decidedMove.getValue());
    }
    public static void botLose()
    {
        statusIndicator = "ATTACKERS WIN";
        statusColor = "#dd2828";
        gameOnGoing = false;
    }
    /**
     * Handles the logic for moving a game piece from one position to another,
     * including capturing and game status updates.
     *
     * @param posFrom The starting position of the move.
     * @param posTo   The ending position of the move.
     * @return A {@link Move} object detailing the move, any captures, and changes in game state.
     */
    public static Move handelMove(Position posFrom, Position posTo) {

        boolean DefenderWins = false;
        String previousStatus = statusIndicator;
        Player.PlayerType previousPlayerType = player.getPlayerType();
        HashMap<Position, GamePiece> capturedPieces = new HashMap<Position, GamePiece>();
        gameBoard.move(posFrom, posTo);
        //checking capture and winning conditions
        DefenderWins = gameBoard.getPieceAt(posTo).type() == GamePiece.Type.KING
                && gameBoard.isCorner(posTo);
        if (!DefenderWins) {
            capturedPieces.put(new Position(posTo.getRow() - 1, posTo.getCol())
                    , checkCapture(posTo, -1, 0)); //up
            capturedPieces.put(new Position(posTo.getRow() + 1, posTo.getCol()),
                    checkCapture(posTo, 1, 0)); //down
            capturedPieces.put(new Position(posTo.getRow(), posTo.getCol() + 1),
                    checkCapture(posTo, 0, 1)); //right
            capturedPieces.put(new Position(posTo.getRow(), posTo.getCol() - 1),
                    checkCapture(posTo, 0, -1)); //left
            // check if the attackers can continue to play
            if (GamePieceFactory.attackerCount < 3) {
                statusIndicator = "DEFENDERS WIN";
                statusColor = "#001aff";
                gameOnGoing = false;
            }
            //check if the defenders can continue to play
            if (GamePieceFactory.defenderCount <= 1) {
                statusIndicator = "ATTACKERS WIN";
                statusColor = "#dd2828";
                gameOnGoing = false;
            }
            //check if the king was captured
            for (GamePiece captured : capturedPieces.values()) {
                if (captured != null && captured.type() == GamePiece.Type.KING) {
                    statusIndicator = "ATTACKERS WIN";
                    statusColor = "#dd2828";
                    gameOnGoing = false;
                    break;
                }
            }
            if (gameOnGoing) {
                // no one wins , game continues
                player.changeTurn();
                if (player.getPlayerType() == Player.PlayerType.DEFENDER) {
                    statusIndicator = "DEFENDERS TURN";
                    statusColor = "#001aff";
                } else {
                    statusIndicator = "ATTACKERS TURN";
                    statusColor = "#dd2828";
                }
            }
        } else {
            //defender wins because king reached the corner
            statusIndicator = "DEFENDERS WIN";
            statusColor = "#001aff";
            gameOnGoing = false;
        }
        return new Move(posFrom, posTo, gameBoard.getPieceAt(posTo), capturedPieces, previousPlayerType,
                player.getPlayerType(), previousStatus, statusIndicator, !gameOnGoing);
    }

    /**
     * Undoes a move, restoring the game state ,objects and data structures to what it was just before the move
     * was made.
     *
     * @param move The move to undo.
     */
    public static void undoMove(Move move) {
        statusIndicator = move.statusBeforeMove();
        player.setPlayerType(move.playerBeforeMove());
        gameBoard.move(move.posTo(), move.posFrom());
        gameOnGoing = true;
        for (Map.Entry<Position, GamePiece> entry : move.capturedPieces().entrySet()) {
            GamePiece value = entry.getValue();
            if (value != null)
                gameBoard.undoCapture(entry.getKey(), value);
        }
    }

    /**
     * Redoes a previously undone move, reapplying the effects of the move to the game state
     * ,objects and data structures.
     *
     * @param move The move to redo.
     */
    public static void redoMove(Move move) {
        statusIndicator = move.statusAfterMove();
        player.setPlayerType(move.playerAfterMove());
        gameBoard.move(move.posFrom(), move.posTo());
        for (Map.Entry<Position, GamePiece> entry : move.capturedPieces().entrySet()) {
            GamePiece value = entry.getValue();
            if (value != null)
                gameBoard.capture(entry.getKey());
        }
        if (move.endedGame())
            gameOnGoing = false;
    }

    /**
     * Returns a list of positions that have changed as a result of a {@link Move}, including
     * moved and captured pieces.
     *
     * @param move The move that has been made.
     * @return A list of positions affected by the move.
     */
    public static HashMap<Position, Boolean> getMoveChanges(Move move) {
        HashMap<Position, Boolean> moveChanges = new HashMap<>();
        moveChanges.put(move.posFrom(),true);
        moveChanges.put(move.posTo(),true);
        for (Map.Entry<Position, GamePiece> entry : move.capturedPieces().entrySet()) {
            if (entry.getValue() != null)
                moveChanges.put(entry.getKey(),false);
        }
        return moveChanges;
    }

    /**
     * Checks if a game piece can be captured based on its position and the positions of adjacent pieces.
     * This method determines the potential for capturing both regular pieces and the king.
     *
     * @param pos    The starting position of the piece to check for capture.
     * @param rowInc The row increment to define the direction for checking (e.g., 1 for down, -1 for up).
     * @param colInc The column increment to define the direction for checking (e.g., 1 for right, -1 for left).
     * @return The captured {@link GamePiece} if a capture is valid, otherwise null.
     */
    private static GamePiece checkCapture(Position pos, int rowInc, int colInc) {
        Position middle = new Position(pos.getRow() + rowInc, pos.getCol() + colInc);
        Position afterMiddle = new Position(middle.getRow() + rowInc, middle.getCol() + colInc);

        if (gameBoard.checkOutOfBorder(middle) || gameBoard.getPieceAt(middle) == null)
            return null;
        if (gameBoard.getPieceAt(middle).type() == GamePiece.Type.KING) {
            return checkCaptureKing(middle);
        } else {
            if (gameBoard.checkOutOfBorder(afterMiddle))
                return null; //border can only be used to capture king
            return checkCaptureRegularPiece(pos, middle, afterMiddle);
        }
    }

    /**
     * Evaluates if a regular game piece (non-king) can be captured based on two adjacent positions and their contents
     *
     * @param pos         The original position from which the capture check starts.
     * @param middle      The position of the piece potentially being captured.
     * @param afterMiddle The position after the piece's position , used to check surrounding conditions.
     * @return The captured {@link GamePiece} if a capture is valid, otherwise null.
     */
    private static GamePiece checkCaptureRegularPiece(Position pos, Position middle, Position afterMiddle) {
        // regular piece can be captured being surrounded by enemy pieces ,corners and the middle

        GamePiece.Type posType = gameBoard.getPieceAt(pos).type();
        GamePiece.Type midType = gameBoard.getPieceAt(middle).type();
        GamePiece afterMid = gameBoard.getPieceAt(afterMiddle);
        if (posType == GamePiece.Type.ATTACKER) {
            // regular piece can be captured being surrounded by enemy pieces ,corners and the middle
            if (midType != posType && (
                    gameBoard.isCorner(afterMiddle)
                            || (gameBoard.isMiddle(afterMiddle) && afterMid == null)
                            || (afterMid != null && afterMid.type() == posType)
            )) return gameBoard.capture(middle);
        } else {
            if (midType == GamePiece.Type.ATTACKER
                    && (gameBoard.isCorner(afterMiddle)
                    || gameBoard.isMiddle(afterMiddle)
                    || (afterMid != null && afterMid.type() != GamePiece.Type.ATTACKER)
            ))
                return gameBoard.capture(middle);
        }
        return null;
    }

    /**
     * Evaluates if the king can be captured by checking the positions surrounding the king.
     *
     * @param middle The position of the king to check for capture.
     * @return The captured {@link GamePiece} (the king piece) if the king can be captured, otherwise null.
     */
    private static GamePiece checkCaptureKing(Position middle) {
        // checks if all the tiles around the king can participate in his capturing
        Position pos1 = new Position(middle.getRow() - 1, middle.getCol());
        Position pos2 = new Position(middle.getRow() + 1, middle.getCol());
        Position pos3 = new Position(middle.getRow(), middle.getCol() - 1);
        Position pos4 = new Position(middle.getRow(), middle.getCol() + 1);
        if (canCaptureKing(pos1) && canCaptureKing(pos2)
                && canCaptureKing(pos3) && canCaptureKing(pos4))
            return gameBoard.capture(middle);
        return null;
    }

    /**
     * Determines if a certain position on the board can help in capturing the king
     *
     * @param pos The position to evaluate if it can participate in the capture of the king.
     * @return true if the position can participate in the capture , false otherwise.
     */
    private static boolean canCaptureKing(Position pos) {
        //borders , middle and attackers can be used in the capturing of a king
        GamePiece piecePos = gameBoard.getPieceAt(pos);
        return gameBoard.checkOutOfBorder(pos) ||
                gameBoard.isMiddle(pos) ||
                (piecePos != null && piecePos.type() == GamePiece.Type.ATTACKER);
    }
}

