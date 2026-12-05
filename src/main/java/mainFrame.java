import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * main class that is responsible for loading the Start frame of the game
 */
public class mainFrame extends Application {
    private static final Logger LOGGER = Logger.getLogger(mainFrame.class.getName());

    /**
     * implementation of the abstract start method from the application class
       ,method runs on the start of the application run and is responsible for loading
       the StartFrame fxml
     * @param primaryStage -  the main window of the JavaFX application - used for changing it
     *                     to a new one in the application start
     */
    public void start(Stage primaryStage){
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxmlFiles/startFrame.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add
                    (Objects.requireNonNull(getClass().getResource("style.css")).toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.show();
        }
        catch(Exception e)
        {
            System.out.println("An error occurred: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "An error occurred while trying to load the FXML.", e);
        }

    }

    /**
     * main method , uses the launch method from the application class
       to load the 'start' method
     * @param args - console arguments (also just regular main method syntax)
     */
    public static void main(String[] args) {
        launch();
    }
}
