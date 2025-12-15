package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.User;
import com.notesapp.service.AuthService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class SettingsController {
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField sharingCodeField;
    @FXML
    private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        sharingCodeField.setText(currentUser.getSharingCode());
    }

    @FXML
    private void handleUpdateUsername() {
        String newUsername = usernameField.getText().trim();
        
        if (newUsername.isEmpty()) {
            showMessage("Username cannot be empty", false);
            return;
        }

        User currentUser = SessionManager.getInstance().getCurrentUser();
        boolean success = authService.updateUser(currentUser.getId(), newUsername, null);
        
        if (success) {
            currentUser.setUsername(newUsername);
            showMessage("Username updated successfully!", true);
        } else {
            showMessage("Failed to update username", false);
        }
    }

    @FXML
    private void handleRegenerateCode() {
        String newCode = authService.generateSharingCode();
        User currentUser = SessionManager.getInstance().getCurrentUser();
        
        boolean success = authService.updateUser(currentUser.getId(), null, newCode);
        
        if (success) {
            currentUser.setSharingCode(newCode);
            sharingCodeField.setText(newCode);
            showMessage("Sharing code regenerated successfully!", true);
        } else {
            showMessage("Failed to regenerate code", false);
        }
    }

    @FXML
    private void handleCopyCode() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(sharingCodeField.getText());
        clipboard.setContent(content);
        showMessage("Sharing code copied to clipboard!", true);
    }

    @FXML
    private void handleBack() {
        App.showDashboard();
    }

    private void showMessage(String message, boolean isSuccess) {
        messageLabel.setText(message);
        messageLabel.setStyle(isSuccess ? 
            "-fx-text-fill: #4CAF50;" : "-fx-text-fill: #f44336;");
        messageLabel.setVisible(true);
    }
}
