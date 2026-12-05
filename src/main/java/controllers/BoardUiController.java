package controllers;

import game.Position;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.BoardUiLogic;
import logic.BotLogic;
import logic.Move;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BoardUiController {
    @FXML
    private GridPane gameGrid;
    @FXML
    private Label gameSituation;
    @FXML
    private Button undoButton, redoButton, playAgainButton, returnToMenuButton;
    private HashMap<Position, Button> buttons;
    private boolean botGame;
    private Move lastMove;
    /**
     * Initializes the game board UI ,
     * This method sets up the game grid with buttons for each position,
     * applies initial styling, and disables gameplay controls until needed.
     */
    public void initialize() {
        BoardUiLogic.initialize();
        Set<Position> boardPositions = BoardUiLogic.getBoardPositions();
        buttons = new HashMap<Position, Button>();
        String existingStyles = gameSituation.getStyle();
        gameSituation.setText(BoardUiLogic.statusIndicator);
        gameSituation.setStyle(existingStyles + "-fx-text-fill: " + BoardUiLogic.statusColor + ";");
        undoButton.setDisable(true);
        redoButton.setDisable(true);
        playAgainButton.setDisable(true);
        playAgainButton.setVisible(false);
        returnToMenuButton.setOnAction(this::showConfirmationDialog);
        lastMove = null;
        for (Position pos : boardPositions) {
            Button btn = new Button();
            // Set the button to fill the grid cell
            btn.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            gameGrid.add(btn, pos.getRow(), pos.getCol()); // Add button to GridPane
            buttons.put(pos, btn); // Add button to the map
        }
        HashMap<Position, Boolean> buttonPosMap = new HashMap<>();
        buttons.keySet().forEach(position -> buttonPosMap.put(position, false));
        updateBoard(buttonPosMap);
    }

    /**
     * Sets the game type, enabling appropriate game logic for bot or human players.
     *
     * @param botGame A boolean indicating whether the game is against a bot.
     */
    public void setGameType(boolean botGame, BotLogic.Difficulty difficulty) {
        this.botGame = botGame;
        if (botGame) {
            BotLogic.initialize(difficulty);
            handleBotAction();
        } else {
            for (Position pos : buttons.keySet())
                buttons.get(pos).setOnAction(event -> handleFirstButtonAction(pos));
        }
    }

    /**
     * Updates the visual representation of the board based on positions that may have changed.
     *
     * @param moveChanges A map of positions that may have changed and their kind
     *                    (a move position or a capture position), which need visual updates.
     */
    private void updateBoard(HashMap<Position, Boolean> moveChanges) {
        String image;
        String addition;
        Button button;
        Position pos;
        for (Map.Entry<Position, Boolean> entry : moveChanges.entrySet()) {
            pos = entry.getKey();
            addition = "";
            if (entry.getValue())
                addition = "move";
            image = BoardUiLogic.getLogicalBackground(pos);
            button = buttons.get(pos);
            button.getStyleClass().add("board-button");
            button.setStyle("-fx-background-image: url('/pictures/" + addition + image + "'); ");
        }
    }

    /**
     * Handles the initial button action by marking valid moves for the selected piece.
     *
     * @param pos The position of the game piece selected.
     */
    private void handleFirstButtonAction(Position pos) {
        if (BoardUiLogic.firstClickValid(pos)) {
            String image = "ValidPosition.jpg";
            Button button;
            List<Position> validMoves = BoardUiLogic.getValidMoves(pos);
            for (Position posValid : validMoves) {
                button = buttons.get(posValid);
                button.getStyleClass().add("board-button");
                button.setStyle("-fx-background-image: url('/pictures/" + image + "'); ");
            }
            for (Position btnPos : buttons.keySet())
                buttons.get(btnPos).setOnAction(event -> handleSecondButtonAction(pos, btnPos, validMoves));
        }
    }

    /**
     * Handles the second button action, which completes a move from one position to another.
     *
     * @param posFrom    Starting position of the move.
     * @param posTo      Ending position of the move.
     * @param validMoves A list of valid positions that the piece in posFrom can be moved to.
     */
    private void handleSecondButtonAction(Position posFrom, Position posTo, List<Position> validMoves) {
        Move move;
        HashMap<Position, Boolean> posMap = new HashMap<>();
        validMoves.forEach(position -> posMap.put(position, false));
        updateBoard(posMap);
        if (BoardUiLogic.secondClickValid(posTo, validMoves)) {
            move = BoardUiLogic.handelMove(posFrom, posTo);
            toNextTurn(botGame, move);
        } else toNextTurn(false, null);
    }

    /**
     * Advances the game to the next turn, updating the UI and state accordingly.
     *
     * @param botTurn A boolean indicating if it is the bots turn.
     * @param move    The last move executed, used for updating the game state.
     */
    private void toNextTurn(boolean botTurn, Move move) {
        HashMap<Position, Boolean> moveChanges = new HashMap<>();
        if (move != null) {
            String existingStyles = gameSituation.getStyle();
            gameSituation.setText(BoardUiLogic.statusIndicator);
            gameSituation.setStyle(existingStyles + "-fx-text-fill: " + BoardUiLogic.statusColor + ";");
            moveChanges = BoardUiLogic.getMoveChanges(move);
            if (lastMove!=null)
            {
                moveChanges.putIfAbsent(lastMove.posFrom(),false);
                moveChanges.putIfAbsent(lastMove.posTo(),false);
            }
            lastMove = move;
            undoButton.setDisable(false);
            undoButton.setOnAction(event -> handleUndo(move));
        }
        updateBoard(moveChanges);
        if (BoardUiLogic.gameOnGoing) {
            if (botTurn) handleBotAction();
            else {
                for (Position pos : buttons.keySet())
                    buttons.get(pos).setOnAction(event -> handleFirstButtonAction(pos));
            }
        } else {
            for (Button button : buttons.values()) {
                //disable all the buttons , game over
                button.setDisable(true);
            }
            playAgainButton.setDisable(false);
            playAgainButton.setOnAction(event -> handlePlayAgain());
            playAgainButton.setVisible(true);
            returnToMenuButton.setOnAction(this::handleReturnToMenu);
        }
    }

    /**
     * Handles updating the board accordingly to notify the player
     * that it is now the bots turn and send a call for logic.BoardUiLogic to make the bot move
     * , calls for toNextTurn to give the player the next move
     */
    private void handleBotAction() {
        Move move;
        String existingStyles = gameSituation.getStyle();
        for (Button button : buttons.values()) {
            //disable all the buttons , computer turn
            button.setDisable(true);
        }
        undoButton.setDisable(true);
        gameSituation.setText("COMPUTER'S TURN");
        gameSituation.setStyle(existingStyles + "-fx-text-fill: #001aff;");
        move = BoardUiLogic.doBotAction();
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(event -> {
            for (Button button : buttons.values()) {
                //disable all the buttons , computer turn
                button.setDisable(false);
            }
            toNextTurn(false, move);
        });
        pause.play();
    }

    /**
     * Handles the undo action to revert the last move made.
     *
     * @param move The move to be undone.
     */
    private void handleUndo(Move move) {
        for (Button button : buttons.values()) {
            button.setDisable(true);
        }
        BoardUiLogic.undoMove(move);
        HashMap<Position, Boolean> moveChanges = BoardUiLogic.getMoveChanges(move);
        updateBoard(moveChanges);
        undoButton.setDisable(true);
        redoButton.setDisable(false);
        redoButton.setOnAction(event -> handleRedo(move));
    }

    /**
     * Handles the redo action to reapply the last undone move.
     *
     * @param move The move to be redone.
     */
    private void handleRedo(Move move) {
        BoardUiLogic.redoMove(move);
        HashMap<Position, Boolean> moveChanges = BoardUiLogic.getMoveChanges(move);
        updateBoard(moveChanges);
        if (BoardUiLogic.gameOnGoing) {
            for (Position pos : buttons.keySet()) {
                buttons.get(pos).setDisable(false);
                buttons.get(pos).setOnAction(event -> handleFirstButtonAction(pos));
            }
        }
        redoButton.setDisable(true);
        undoButton.setDisable(false);
        undoButton.setOnAction(event -> handleUndo(move));
    }

    /**
     * Handles the action to restart the game, resetting the board and all controls.
     */
    private void handlePlayAgain() {
        BoardUiLogic.restart();
        gameGrid.getChildren().clear();
        initialize();
        BotLogic.Difficulty difficulty;
        if (botGame) difficulty = BotLogic.getBotDifficulty();
        else difficulty = BotLogic.Difficulty.NONE;
        setGameType(botGame, difficulty);
    }

    /**
     * method loads the start frame fxml after a game is finished allowing the player to load a new game
     * , maybe a different variation of it.
     *
     * @param event - the source of the ActionEvent (the returnToMenu button) that triggered the event ,
     *              used for then getting the scene of the button and change it to the new one
     */
    private void handleReturnToMenu(ActionEvent event) {
        Logger LOGGER = Logger.getLogger(StartFrameController.class.getName());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxmlFiles/startFrame.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "An error occurred while trying to load the FXML.", e);
        }
    }

    /**
     * method loads up a confirmation dialog for the return to menu button
     * @param event - the source of the ActionEvent (the returnToMenu button) that triggered the event ,
     *              used for passing to handleReturnToMenu method then getting the scene of the button
     *              and change it to the new one
     */
    private void showConfirmationDialog(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Action");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to return to MENU ? \n (game progress will be lost)");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> response = alert.showAndWait();
        if (response.isPresent() && response.get() == ButtonType.YES)
            handleReturnToMenu(event);
    }
}