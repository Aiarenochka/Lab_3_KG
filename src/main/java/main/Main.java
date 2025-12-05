package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/main/main.fxml")));

        stage.setTitle("Лабораторна робота №4-6 - Space Interceptor");
        // Змінив розмір на більш компактний: 1200x800
        stage.setScene(new Scene(root, 1200, 800));
        // Дозволяємо змінювати розмір вікна, якщо треба
        stage.setResizable(true);
        stage.show();
    }
}