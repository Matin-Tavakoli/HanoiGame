package org.example.hanoigmaee;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Pane root = fxmlLoader.load();
        Scene scene = new Scene(root, 800, 600);


        HelloController controller = fxmlLoader.getController();
        scene.setOnKeyPressed(controller::handleKeyPress);

        stage.setTitle("Tower of Hanoi");
        stage.setScene(scene);
        stage.show();
        root.setFocusTraversable(true);
        root.requestFocus();


        root.requestFocus();
    }

    public static void main(String[] args) {
        launch();
    }
}
