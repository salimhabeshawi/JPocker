package com.jpoker.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class JPokerApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jpoker/ui/main.fxml"));
        Scene scene = new Scene(loader.load());
        // add stylesheet
        scene.getStylesheets().add(getClass().getResource("/com/jpoker/ui/styles.css").toExternalForm());
        stage.setTitle("JPoker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
