
package org.stockmaster;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("views/dashboard"), 1200, 800);
        // Load global CSS
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        stage.setTitle("StockMaster - Premium Inventory Management");
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        String path = fxml.startsWith("views/") ? fxml : "views/" + fxml;
        scene.setRoot(loadFXML(path));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        // Handle cases where fxml might or might not have the extension or directory
        if (!fxml.endsWith(".fxml")) {
            // It gets complicated if we don't normalize, but for now assuming "views/name"
            // format or just "name"
            // The argument passed to setRoot calls loadFXML.
        }
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}

