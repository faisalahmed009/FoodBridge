package foodbridge;

import foodbridge.view.AppView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point for the FoodBridge JavaFX Desktop Application.
 * Initializes the JavaFX runtime and presents the main application window.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Instantiate application view coordinator and open login screen
        AppView appView = new AppView(primaryStage);
        appView.showLogin();
    }

    /**
     * Standard main method to launch the JavaFX application.
     * Compatible with Maven JavaFX plugin execution.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
