package logic;

import game.GamePiece;
import game.Player;
import game.Position;

import java.util.HashMap;

/**
 * record class representing the information of a certain move in the game
 * @param posFrom - the 'from' {@link Position} of the move
 * @param posTo - the 'to' {@link Position} of the move
 * @param piece - the piece object that 'made' the move
 * @param capturedPieces - list of game.GamePiece objects holding the pieces that were captured
 *                       in this move (empty if no pieces were captured)
 * @param playerBeforeMove - enum variable representing the player type before the move
 * @param playerAfterMove - enum variable representing the player type after the move
 * @param statusBeforeMove - string representing the game situation before the move
 * @param statusAfterMove - string representing the game situation after the move
 * @param endedGame - boolean that determines if the move ended the game
 */
public record Move(Position posFrom, Position posTo, GamePiece piece , HashMap<Position, GamePiece> capturedPieces,
                   Player.PlayerType playerBeforeMove, Player.PlayerType playerAfterMove, String statusBeforeMove,
                   String statusAfterMove, boolean endedGame) {
}
