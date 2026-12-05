package logic;

import game.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * record class that represents a logic.Path from the king position to a certain corner on the board
   , used in the logic.BotLogic class to help calculate the grade for each theoretical move based on
   the available paths it opens to the king
 * @param positionsInPath - list of {@link Position} objects representing the entire path
 * @param nextBestMove - represents the {@link Position} of the move that covers the most positions
 *                    from the current king position to the corner of the path
 * @param corner - represents the corner to which the path leads to
 * @param amountOfMoves - the minimum amount of moves that will lead to the path according to the current board state
 */
public record Path (List<Position> positionsInPath,Position nextBestMove, Position corner , int amountOfMoves) {

    public Path(List<Position> positionsInPath,Position nextBestMove , Position corner , int amountOfMoves) {
        this.positionsInPath = new ArrayList<Position>(positionsInPath);
        this.nextBestMove = nextBestMove;
        this.corner = corner;
        this.amountOfMoves = amountOfMoves;
    }
}
