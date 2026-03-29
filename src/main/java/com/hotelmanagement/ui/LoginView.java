package com.hotelmanagement.ui;

import com.hotelmanagement.model.Employee;
import com.hotelmanagement.persistence.DataStore;
import com.hotelmanagement.ui.controls.AnalogClock;
import com.hotelmanagement.ui.util.AlertUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.ZoneId;
import java.util.Optional;
import java.util.function.Consumer;

public class LoginView {
    private final BorderPane root;

    public LoginView(DataStore dataStore, Consumer<Employee> onLoginSuccess) {
        this.root = new BorderPane();
        root.getStyleClass().add("login-root");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.getStyleClass().add("primary-button");

        Label titleMain = new Label("Hotel");
        titleMain.getStyleClass().add("title-main");
        Label titleSub = new Label("Management System");
        titleSub.getStyleClass().add("title-sub");
        Label subtitle = new Label("Login");

        usernameField.setMaxWidth(260);
        passwordField.setMaxWidth(260);
        loginButton.setMaxWidth(260);

        VBox form = new VBox(10, titleMain, titleSub, subtitle, usernameField, passwordField, loginButton);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(30));
        form.setMaxWidth(360);
        form.setFillWidth(false);
        form.getStyleClass().add("login-form");

        AnalogClock london = new AnalogClock("London", ZoneId.of("Europe/London"));
        AnalogClock tokyo = new AnalogClock("Tokyo", ZoneId.of("Asia/Tokyo"));
        AnalogClock istanbul = new AnalogClock("Istanbul", ZoneId.of("Europe/Istanbul"));

        HBox clocks = new HBox(24, london, tokyo, istanbul);
        clocks.setAlignment(Pos.CENTER);
        clocks.setPadding(new Insets(20));
        root.setTop(clocks);

        root.setCenter(form);
        BorderPane.setAlignment(form, Pos.TOP_CENTER);

        Runnable attemptLogin = () -> {
            String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                AlertUtil.showError("Login Failed", "Username and password are required.");
                return;
            }
            Optional<Employee> employee = dataStore.authenticate(username, password);
            if (employee.isPresent()) {
                onLoginSuccess.accept(employee.get());
            } else {
                AlertUtil.showError("Login Failed", "Invalid username or password.");
            }
        };

        loginButton.setOnAction(event -> attemptLogin.run());
        passwordField.setOnAction(event -> attemptLogin.run());
    }

    public Parent getRoot() {
        return root;
    }
}
