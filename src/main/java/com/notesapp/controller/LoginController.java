package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.User;
import com.notesapp.service.AuthService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }

        User user = authService.login(email, password);
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            App.showDashboard();
        } else {
            showError("Invalid email or password");
        }
    }

    @FXML
    private void handleSignupRedirect() {
        App.showSignup();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
