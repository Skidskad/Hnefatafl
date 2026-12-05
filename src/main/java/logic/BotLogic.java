package logic;

import game.GameBoard;
import game.GamePiece;
import game.Position;

import java.util.*;
import java.util.function.BiFunction;

/**
 * Provides the logic for the bot to choose moves based on heuristic evaluations.
 * The bot assesses possible moves by grading each based on potential game outcomes,
 * aiming to add grading to moves if they contain benefits like capturing pieces and advancing towards game-winning positions,
 * while removing grading points if a move gives the opponent advantages.
 */
public class BotLogic {
    public enum Difficulty {
        NONE, EASY,MEDIUM, HARD
    }
    private static final List<BiFunction<HashMap<Position, List<Position>>, List<Position>,
            AbstractMap.SimpleEntry<Position, Position>>> MoveChoosingMethods = Arrays.asList(
            BotLogic::chooseMoveEasy,BotLogic::chooseMoveMedium,BotLogic::chooseMoveHard
    );
    private static Position kingPos;
    private static List<Path> kingPathsToBorder;
    private static Difficulty botDifficulty;

    private static final Random random = new Random();

    /**
     * initializes the bots algorithmic variables (kingPos and kingPathsToBorder)
     * and sets the difficulty the bot should play at
     * @param difficulty - players chosen bot difficulty
     */
    public static void initialize(Difficulty difficulty)
    {
        kingPos =  new Position(GameBoard.BOARD_SIZE / 2, GameBoard.BOARD_SIZE / 2);
        kingPathsToBorder = new ArrayList<Path>();
        botDifficulty = difficulty;
    }

    /**
     * method for getting the current active in-game bot difficulty level
     * @return - a {@link Difficulty} enum value
     */
    public static Difficulty getBotDifficulty()
    {
        return botDifficulty;
    }
    /**
     * Chooses the best move for the bot based on the move choosing method
     * relevant to the players chosen difficulty
     * @param botPossibilities A map of positions (posFroms) as keys , for each key the
     *                         value is a list of positions (posTos) each posFrom-posTo
     *                         represents a possible move of the bot
     * @param playerPiecesPoses A list of positions occupied by player's pieces.
     * @return A simple entry containing the best move's start and end positions.
     */
    public static AbstractMap.SimpleEntry<Position, Position> chooseMove
    (HashMap<Position, List<Position>> botPossibilities, List<Position> playerPiecesPoses)
    {
        if (botPossibilities.isEmpty())
            return null;
        return MoveChoosingMethods.get(botDifficulty.ordinal()-1)
                .apply(botPossibilities,playerPiecesPoses);
    }
    //region moveChoosingMethods

    /**
     * Chooses the best move for the bot randomly , simulating a very new player
     * that does not understand the game mechanics very well.
     * @param botPossibilities A map of positions (posFroms) as keys , for each key the
     *                         value is a list of positions (posTos) each posFrom-posTo
     *                         represents a possible move of the bot
     * @param playerPiecesPoses A list of positions occupied by player's pieces.
     * @return A simple entry containing the best move's start and end positions.
     */
    public static AbstractMap.SimpleEntry<Position, Position> chooseMoveEasy
    (HashMap<Position, List<Position>> botPossibilities, List<Position> playerPiecesPoses)
    {
        List<Position> keysAsArray = new ArrayList<>(botPossibilities.keySet());
        Position randomPosFrom = keysAsArray.get(random.nextInt(keysAsArray.size()));
        List<Position> positions = botPossibilities.get(randomPosFrom);
        Position randomPosTo = positions.get(random.nextInt(positions.size()));
        return new AbstractMap.SimpleEntry<>(randomPosFrom, randomPosTo);
    }
    /**
     * Chooses the best move for the bot based on heuristic grading methods of possible moves.
     * Evaluates each possible move only based on advantages for the bot without checking potential
     * counter moves by the player , the method then selects the one with the highest score simulating a
     * mediocre player of the game , updating the paths of the king to the corners resulting from the chosen moves
     * @param botPossibilities A map of positions (posFroms) as keys , for each key the
     *                         value is a list of positions (posTos) each posFrom-posTo
     *                         represents a possible move of the bot
     * @param playerPiecesPoses A list of positions occupied by player's pieces.
     * @return A simple entry containing the best move's start and end positions.
     */
    public static AbstractMap.SimpleEntry<Position, Position> chooseMoveMedium
            (HashMap<Position, List<Position>> botPossibilities, List<Position> playerPiecesPoses)
    {
        AbstractMap.SimpleEntry<Position, Position> chosenMove;
        AbstractMap.SimpleEntry<Double, List<Path>> moveResults;

        HashMap<Double,AbstractMap.SimpleEntry<Position, Position>> moveGradingMap
                = new HashMap<>();
        HashMap<AbstractMap.SimpleEntry<Position, Position>,List<Path>> movePathsMap
                = new HashMap<>();
        List<Double> gradeList = new ArrayList<>();
        double grade;
        for (Position posFrom : botPossibilities.keySet()) {
            for (Position posTo : botPossibilities.get(posFrom)) {
                moveResults = gradeMove(posFrom, posTo, playerPiecesPoses);
                grade = moveResults.getKey();
                AbstractMap.SimpleEntry<Position, Position> move
                        = new AbstractMap.SimpleEntry<>(posFrom, posTo);
                moveGradingMap.put(grade,move);
                movePathsMap.put(move,moveResults.getValue());
                gradeList.add(grade);
            }
        }
        Collections.sort(gradeList);
        chosenMove = moveGradingMap.get(gradeList.get((int)(gradeList.size()*0.8)));
        kingPathsToBorder = movePathsMap.get(chosenMove);
        if (BoardUiLogic.gameBoard.getPieceAt(chosenMove.getKey()).type() == GamePiece.Type.KING)
            kingPos = chosenMove.getKey();
        return chosenMove;
    }
    /**
     * Chooses the best move for the bot based on heuristic grading methods of possible moves.
     * Evaluates each possible move while adding grading points on potential advantages for the bot
     * and taking down grading points on potential advantages the player can use in counter moves.
     * the method then selects the one with the highest score simulating a very
     * advanced player of the game , updating the paths of the king to the corners resulting from the chosen moves
     * @param botPossibilities A map of positions (posFroms) as keys , for each key the
     *                         value is a list of positions (posTos) each posFrom-posTo
     *                         represents a possible move of the bot
     * @param playerPiecesPoses A list of positions occupied by player's pieces.
     * @return A simple entry containing the best move's start and end positions.
     */
    public static AbstractMap.SimpleEntry<Position, Position> chooseMoveHard
            (HashMap<Position, List<Position>> botPossibilities, List<Position> playerPiecesPoses) {
        Position chosenPosFrom = null, chosenPosTo = null;
        AbstractMap.SimpleEntry<Double, List<Path>> moveResults;
        List<Path> chosenMoveKingPaths = new ArrayList<>();
        double grade, maxGrade = -1000000000;

        for (Position posFrom : botPossibilities.keySet()) {
            for (Position posTo : botPossibilities.get(posFrom)) {
                moveResults = gradeMove(posFrom, posTo, playerPiecesPoses);
                grade = moveResults.getKey();
                if (grade > maxGrade) {
                    maxGrade = grade;
                    chosenPosFrom = posFrom;
                    chosenPosTo = posTo;
                    chosenMoveKingPaths = moveResults.getValue();
                }
            }
        }
        kingPathsToBorder = chosenMoveKingPaths;
        if (BoardUiLogic.gameBoard.getPieceAt(chosenPosFrom).type() == GamePiece.Type.KING)
            kingPos = chosenPosTo;
        return new AbstractMap.SimpleEntry<>(chosenPosFrom, chosenPosTo);
    }

    //endregion
    /**
     * Grades a move by evaluating its potential outcomes , The grading takes into account
     * various factors such as winning chances, captures, and strategic position advancements.
     * @param posFrom The starting position of the move.
     * @param posTo The ending position of the move.
     * @param playerPiecesPoses Positions of player pieces for counter-move evaluations.
     * @return A simple entry with the grade of the move and the new paths for the king resulting from the move.
     */
    private static AbstractMap.SimpleEntry<Double, List<Path>> gradeMove
    (Position posFrom, Position posTo, List<Position> playerPiecesPoses) {
        double grade = 0;
        List<Position> validMoves;
        List<Position> temp = new ArrayList<Position>(playerPiecesPoses);
        AbstractMap.SimpleEntry<Double, List<Path>> newKingPaths;
        Move botmove, playerMove;
        botmove = BoardUiLogic.handelMove(posFrom, posTo);
        grade += gradeWinChance(botmove);
        if (grade != 0)
        {
            BoardUiLogic.undoMove(botmove);
            return new AbstractMap.SimpleEntry<>(grade, new ArrayList<Path>());
        }
        grade += 2*gradeCapturesChance(botmove);
        newKingPaths = gradeKingPaths(botmove);
        grade += 4*newKingPaths.getKey();
        grade += 4*gradeMoveOnPath(botmove);
        for (Map.Entry<Position, GamePiece> entry : botmove.capturedPieces().entrySet())
            if (entry.getValue() != null) {
                temp.remove(entry.getKey());
            }
        for (Position playerPosFrom : temp) {
            validMoves = BoardUiLogic.getValidMoves(playerPosFrom);
            for (Position playerPosTo : validMoves) {
                playerMove = BoardUiLogic.handelMove(playerPosFrom, playerPosTo);
                grade -= gradeWinChance(playerMove);
                grade -= 2*gradeCapturesChance(playerMove);
                grade -= gradeCanBlockPaths(playerMove, newKingPaths.getValue());
                BoardUiLogic.undoMove(playerMove);
            }
        }
        BoardUiLogic.undoMove(botmove);
        return new AbstractMap.SimpleEntry<>(grade, newKingPaths.getValue());
    }

    // region heuristic grading methods
    /**
     * heuristic method for grading a move based off of whether it can lead to winning the game
     * @param move - the move to be graded
     * @return - grading of the move based on the specific heuristic in question.
     */
    private static double gradeWinChance(Move move) {
        if (move.endedGame())
            return 1000000000;
        return 0;
    }
    /**
     * heuristic method for grading a move based off of the captures it causes
     * @param move - the move to be graded
     * @return - grading of the move based on the specific heuristic in question.
     */
    private static double gradeCapturesChance(Move move) {
        double grade = 0;
        for (Map.Entry<Position, GamePiece> entry : move.capturedPieces().entrySet()) {
            if (entry.getValue() != null) {
                grade += 3;
            }
        }
        return grade;
    }
    /**
     * heuristic method for grading a move based off of whether it can block one or more
       of the kings paths to the corners
     * @param move - the move to be graded
     * @return - grading of the move based on the specific heuristic in question.
     */
    private static double gradeCanBlockPaths(Move move, List<Path> newPaths) {
        double grade = 0;
        int pathBlockPoints;
        for (Path path : newPaths) {
            if (path.positionsInPath().contains(move.posTo())) {
                pathBlockPoints = 4 - path.amountOfMoves();
                grade += Math.max(pathBlockPoints, 0);
            }
        }
        return grade;
    }
    /**
     * heuristic method for grading a move based off of whether the move is made by the king
     * and is on a certain path to one of the corners
     * @param move - the move to be graded
     * @return - grading of the move based on the specific heuristic in question.
     */
    private static double gradeMoveOnPath(Move move) {
        double grade = 0;
        if (move.piece().type() == GamePiece.Type.KING) {
            for (Path path : kingPathsToBorder) {
                if (move.posTo() == path.nextBestMove())
                    grade += 10-path.amountOfMoves();
                else if (path.positionsInPath().contains(move.posTo()))
                    grade += ((double) path.positionsInPath().indexOf(move.posTo())
                            / path.positionsInPath().indexOf(path.nextBestMove()))*2;
            }
        }
        return grade;
    }
    /**
     * heuristic method for grading a move based off of the new paths to the corners
     * for the king that it creates (based on length and amount of moves it takes to complete it)
     * @param move - the move to be graded
     * @return - grading of the move based on the specific heuristic in question.
     */
    private static AbstractMap.SimpleEntry<Double, List<Path>> gradeKingPaths(Move move) {
        double grade = 0;
        int pathLengthPoints;
        Position moveKingPos = kingPos;
        if (move.piece().type() == GamePiece.Type.KING)
            moveKingPos = move.posTo();
        List<Path> newPaths = findAllKingPaths(GameBoard.getCorners(), moveKingPos);
        for (Path path : newPaths) {
            pathLengthPoints = 10 - path.amountOfMoves();
            grade += Math.max(pathLengthPoints, 0);
        }
        return new AbstractMap.SimpleEntry<>(grade, newPaths);
    }
    //endregion

    /**
     * method that implements the BFS - shortest paths algorithm to go through the entire board
     * (starting from the kings current position) to search for the shortest paths to all the corners
     * on the board
     * @param corners - list of positions containing all the corners on the board
     * @param moveKingPos - the current position of the king
     * @return - the list of logic.Path objects representing the new paths to the corners
     * available to the king according to the current boards state
     */
    private static List<Path> findAllKingPaths(List<Position> corners, Position moveKingPos) {
        HashMap<Position, Position> parentMap = new HashMap<>();
        Queue<Position> queue = new LinkedList<>();
        HashSet<Position> visited = new HashSet<>();
        List<Path> pathsToCorners = new ArrayList<Path>();
        Position former = null, current;
        queue.add(moveKingPos);
        visited.add(moveKingPos);
        parentMap.put(moveKingPos, null);
        GamePiece piece = BoardUiLogic.gameBoard.getPieceAt(moveKingPos);
        while (!queue.isEmpty() && pathsToCorners.size() < corners.size()) {
            current = queue.poll();
            if (former != null)
                BoardUiLogic.gameBoard.move(former, current);
            if (corners.contains(current)) {
                pathsToCorners.add(reconstructPath(parentMap, current));
            }

            for (Position next : BoardUiLogic.getValidMoves(current)) {
                if (!visited.contains(next)) {
                    queue.add(next);
                    visited.add(next);
                    parentMap.put(next, current);
                }
            }
            former = current;
        }
        if (former != null)
            BoardUiLogic.gameBoard.move(former, moveKingPos);
        int i = 1;
        return pathsToCorners;
    }

    /**
     * Used by findAllKingPaths and the parentMap (previous - next) relations it creates
     * and follows it to reconstruct a certain path to a corner in a list format .
     * @param parentMap - (previous - next ) relations map that can be used to reconstruct a path
     *                  to each of the positions it holds following the previous positions until the first
     *                  position (starting position)
     * @param end - a position representing a certain corner (the end of the path that needs to be
     *            reconstructed
     * @return - the new logic.Path object that is constructed based on the parent map
     */
    private static Path reconstructPath(HashMap<Position, Position> parentMap, Position end) {
        LinkedList<Position> pathPoses = new LinkedList<>();
        for (Position at = end; at != null; at = parentMap.get(at)) {
            pathPoses.addFirst(at);
        }
        Position nextBestMove;
        if(pathPoses.size()>1)
            nextBestMove = pathPoses.get(1);
        else
            nextBestMove = pathPoses.get(0);
        return new Path(fillPositions(pathPoses), nextBestMove, end, pathPoses.size() - 1);
    }

    /**
     * method that fills in the 'in between' positions between each move in a path
     * that is created in reconstructPath method , used for checking if a certain move of the player
     * can block one or more of the paths.
     * @param positions - the position list containing all the move positions of the initial path
     * @return - a list of positions (path) including all the in between positions
     */
    public static List<Position> fillPositions(List<Position> positions) {
        List<Position> newPositions = new ArrayList<>();
        Position current = positions.get(0);
        int curRow, curCol, nextRow, nextCol;
        newPositions.add(current);
        for (int i = 1; i < positions.size(); i++) {

            Position next = positions.get(i);
            curRow = current.getRow();
            curCol = current.getCol();
            nextRow = next.getRow();
            nextCol = next.getCol();

            if (curRow == next.getRow() && curCol != nextCol) {
                if (curCol < nextCol)
                    for (int col = curCol + 1; col < nextCol; col++) {
                        newPositions.add(new Position(curRow, col));
                    }
                else
                    for (int col = curCol - 1; col > nextCol; col--) {
                        newPositions.add(new Position(curRow, col));
                    }
            }

            if (curCol == nextCol && curRow != nextRow) {
                if (curRow < nextRow)
                    for (int row = curRow + 1; row < next.getRow(); row++) {
                        newPositions.add(new Position(row, curCol));
                    }
                else
                    for (int row = curRow - 1; row > next.getRow(); row--) {
                        newPositions.add(new Position(row, curCol));
                    }
            }
            newPositions.add(next);
            current = next;
        }

        return newPositions;
    }

}
