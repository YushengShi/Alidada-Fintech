package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import storage.AppState;
import storage.DataSeeder;

//Main application class for Alidada
//Handles initialization and pre-population of demo data
public class AlidadaApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        AppState.initialize();   // 全局 registry、queue、paymentService
        DataSeeder.preload();    // demo user + demo transaction

        Parent root = FXMLLoader.load(
                getClass().getResource("/ui/login_system/LoginPage.fxml")
        );

        stage.setTitle("Alidada Login");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
