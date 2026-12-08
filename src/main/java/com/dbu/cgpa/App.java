package com.dbu.cgpa;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Main JavaFX Application class for the CGPA Calculator.
 */
public class App extends Application {
    private static final String REMEMBERED_LOGIN_KEY = "admin.login.remembered";

    @Override
    public void start(Stage primaryStage) throws IOException {
        Preferences preferences = Preferences.userNodeForPackage(App.class);
        if (AdminCredentials.isConfigured(preferences)) {
            showLogin(primaryStage, preferences);
        } else {
            showSetup(primaryStage, preferences);
        }
    }

    private void showSetup(Stage stage, Preferences preferences) {
        Label title = new Label("Set Up Administrator Login");
        title.getStyleClass().add("app-title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose an admin username");
        usernameField.getStyleClass().add("form-input");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password (at least 8 characters)");
        passwordField.getStyleClass().add("form-input");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");
        confirmPasswordField.getStyleClass().add("form-input");

        Label errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-text-fill: #B91C1C;");

        Button setupButton = new Button("Save Admin Login");
        setupButton.getStyleClass().add("btn-primary");
        setupButton.setDefaultButton(true);
        setupButton.setMaxWidth(Double.MAX_VALUE);
        setupButton.setOnAction(event -> attemptSetup(
                stage, preferences, usernameField, passwordField, confirmPasswordField, errorLabel));

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(12);
        fields.add(new Label("Username:"), 0, 0);
        fields.add(usernameField, 1, 0);
        fields.add(new Label("Password:"), 0, 1);
        fields.add(passwordField, 1, 1);
        fields.add(new Label("Confirm:"), 0, 2);
        fields.add(confirmPasswordField, 1, 2);
        GridPane.setHgrow(usernameField, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(passwordField, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(confirmPasswordField, javafx.scene.layout.Priority.ALWAYS);

        VBox root = new VBox(16, title, fields, errorLabel, setupButton);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER_LEFT);
        root.getStyleClass().add("root-container");

        showAuthenticationWindow(stage, root, "CGPA Calculator - Admin Setup", 500, 330);
        usernameField.requestFocus();
    }

    private void attemptSetup(
            Stage stage,
            Preferences preferences,
            TextField usernameField,
            PasswordField passwordField,
            PasswordField confirmPasswordField,
            Label errorLabel) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        char[] password = passwordField.getText().toCharArray();
        char[] confirmation = confirmPasswordField.getText().toCharArray();
        passwordField.clear();
        confirmPasswordField.clear();

        try {
            if (username.isEmpty()) {
                errorLabel.setText("Enter a username.");
                return;
            }
            if (password.length < 8) {
                errorLabel.setText("Choose a password with at least 8 characters.");
                return;
            }
            if (!Arrays.equals(password, confirmation)) {
                errorLabel.setText("The passwords do not match.");
                return;
            }

            AdminCredentials.save(preferences, username, password);
            preferences.remove(REMEMBERED_LOGIN_KEY);
            preferences.flush();
            try {
                showCalculator(stage);
            } catch (IOException e) {
                errorLabel.setText("Could not open the calculator: " + e.getMessage());
            }
        } catch (GeneralSecurityException | BackingStoreException e) {
            errorLabel.setText("Could not save the admin login: " + e.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void showLogin(Stage stage, Preferences preferences) {
        Label title = new Label("Administrator Login");
        title.getStyleClass().add("app-title");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Admin username");
        usernameField.getStyleClass().add("form-input");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Admin password");
        passwordField.getStyleClass().add("form-input");

        Label errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-text-fill: #B91C1C;");

        Button loginButton = new Button("Log In");
        loginButton.getStyleClass().add("btn-primary");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> attemptLogin(
                stage, preferences, usernameField, passwordField, errorLabel));

        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(12);
        fields.add(new Label("Username:"), 0, 0);
        fields.add(usernameField, 1, 0);
        fields.add(new Label("Password:"), 0, 1);
        fields.add(passwordField, 1, 1);
        GridPane.setHgrow(usernameField, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(passwordField, javafx.scene.layout.Priority.ALWAYS);

        VBox root = new VBox(16, title, fields, errorLabel, loginButton);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER_LEFT);
        root.getStyleClass().add("root-container");

        showAuthenticationWindow(stage, root, "CGPA Calculator - Administrator Login", 390, 260);
        usernameField.requestFocus();
    }

    private void showAuthenticationWindow(Stage stage, VBox root, String title, int width, int height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(getClass()
                .getResource("/com/dbu/cgpa/css/style.css").toExternalForm());
        stage.setTitle(title);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    private void attemptLogin(
            Stage stage,
            Preferences preferences,
            TextField usernameField,
            PasswordField passwordField,
            Label errorLabel) {
        char[] password = passwordField.getText().toCharArray();
        passwordField.clear();
        boolean valid;
        try {
            valid = AdminCredentials.matches(preferences, usernameField.getText(), password);
        } catch (GeneralSecurityException e) {
            errorLabel.setText("Could not verify the admin login: " + e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
        }

        if (!valid) {
            errorLabel.setText("Invalid username or password.");
            return;
        }

        try {
            showCalculator(stage);
        } catch (IOException e) {
            errorLabel.setText("Could not open the calculator: " + e.getMessage());
        }
    }

    private void showCalculator(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dbu/cgpa/view/CgpaView.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 880, 740);
        scene.getStylesheets().add(getClass().getResource("/com/dbu/cgpa/css/style.css").toExternalForm());

        primaryStage.setTitle("CGPA Calculator - DBU Academic Standing System");
        primaryStage.setMinWidth(760);
        primaryStage.setMinHeight(620);
        primaryStage.setResizable(true);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
