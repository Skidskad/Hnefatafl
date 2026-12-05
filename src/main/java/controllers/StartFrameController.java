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
import javafx.application.Platform;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller class for the start frame fxml file
 */
public class StartFrameController {
    @FXML
    private Button local1V1;
    @FXML
    private Button PvC;
    @FXML
    private Button exit;
    private static final Logger LOGGER = Logger.getLogger(StartFrameController.class.getName());

    /**
     * method sets both of the start frame buttons to load up the boardUI fxml
     but also send a value representing if the game is a PvP game or a PvC game
     , a value which the boardUI controller class will know to handle
     */
    public void initialize() {
        local1V1.setOnAction(event -> loadGame(event, false));
        PvC.setOnAction(event -> loadGame(event, true));
        exit.setOnAction(event -> exitApplication());
    }

    /**
     * method used to load the matching fxml file according to the user's choice
     and pass a boolean value to its controller considering if the game is a PVP game
     or a PvC game
     * @param event - the source of the ActionEvent (the button) that triggered the event ,
    used for then getting the scene of the button and change it to the new one
     * @param botGame - boolean variable representing if the game that is to be loaded is a PvP
    or a PvC
     */
    private void loadGame(ActionEvent event, boolean botGame) {
        String fxmlFile;
        if (botGame)
            fxmlFile = "/fxmlFiles/difficultySelection.fxml";
        else
            fxmlFile = "/fxmlFiles/boardUI.fxml";
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();
            if (!botGame)
            {
                BoardUiController controller = loader.getController();
                controller.setGameType(false, BotLogic.Difficulty.NONE);
            }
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

    /**
     * method responsible for exiting the application and closing the game UI
     */
    private void exitApplication()
    {
        Platform.exit();
        System.exit(0);
    }
}

