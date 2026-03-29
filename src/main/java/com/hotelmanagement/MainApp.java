package com.hotelmanagement;

import com.hotelmanagement.model.Employee;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.LoginView;
import com.hotelmanagement.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private DataStore dataStore;

    @Override
    public void start(Stage primaryStage) {
        dataStore = new DataStore();
        dataStore.load();

        showLogin(primaryStage);
    }

    private void showLogin(Stage stage) {
        LoginView loginView = new LoginView(dataStore, employee -> showMain(stage, employee));
        Scene scene = new Scene(loginView.getRoot(), 1100, 720);
        applyStyles(scene);
        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void showMain(Stage stage, Employee employee) {
        MainView mainView = new MainView(dataStore, employee, () -> showLogin(stage));
        Scene scene = new Scene(mainView.getRoot(), 1200, 800);
        applyStyles(scene);
        stage.setScene(scene);
        stage.show();
    }

    private void applyStyles(Scene scene) {
        String stylesheet = getClass().getResource("/com/hotelmanagement/style.css").toExternalForm();
        scene.getStylesheets().add(stylesheet);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
