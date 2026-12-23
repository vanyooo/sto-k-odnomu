package ru.stokotnomu;

import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import ru.stokotnomu.controller.SetupController;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) {
        SetupController controller = new SetupController(stage);
        stage.setTitle("Сто к одному");
        Scene scene = new Scene(controller.createView(), 1100, 650);
        var stylesheet = getClass().getResource("/styles.css");
        if (stylesheet != null) scene.getStylesheets().add(stylesheet.toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
