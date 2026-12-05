package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import logic.BotLogic;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DifficultySelection {
    @FXML
    private Button easy;
    @FXML
    private Button hard;
    @FXML
    private Button medium;
    @FXML
    private Button returnToMenu;
    private static final Logger LOGGER = Logger.getLogger(StartFrameController.class.getName());
    /**
     * method sets the difficulty selection difficulty buttons to load up the boardUI fxml
     but also send a value representing the difficulty the bot should play at
     , a value which the boardUIController class and logic.BotLogic class will know to handle
     */
    public void initialize() {
        easy.setOnAction(event -> loadGame(event, BotLogic.Difficulty.EASY));
        medium.setOnAction(event -> loadGame(event, BotLogic.Difficulty.MEDIUM));
        hard.setOnAction(event -> loadGame(event, BotLogic.Difficulty.HARD));
        returnToMenu.setOnAction(this::handleReturnToMenu);
    }
    /**
     * method used to load the boardUI fxml file , set the game type as a PVC game
     and pass a boolean value to its controller representing the difficulty the bot should play at
     * @param event - the source of the ActionEvent (the button) that triggered the event ,
    used for then getting the scene of the button and change it to the new one
     * @param difficulty - chosen difficulty of the bot
     */
    private void loadGame(ActionEvent event, BotLogic.Difficulty difficulty) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxmlFiles/boardUI.fxml"));
            Parent root = loader.load();
            BoardUiController controller = loader.getController();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add
                    (Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
            stage.setScene(scene);
            stage.show();
            controller.setGameType(true,difficulty);
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "An error occurred while trying to load the FXML.", e);
        }
    }
    private void handleReturnToMenu(ActionEvent event)
    {
        // make this a global method somehow

        Logger LOGGER = Logger.getLogger(StartFrameController.class.getName());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxmlFiles/startFrame.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add
                    (Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "An error occurred while trying to load the FXML.", e);
        }
    }
}
