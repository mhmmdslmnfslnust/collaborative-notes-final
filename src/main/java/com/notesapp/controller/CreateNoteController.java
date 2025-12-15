package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.User;
import com.notesapp.service.NoteService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CreateNoteController {
    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ComboBox<String> statusComboBox;
    @FXML
    private ComboBox<String> priorityComboBox;
    @FXML
    private Label errorLabel;

    private final NoteService noteService = new NoteService();

    @FXML
    public void initialize() {
        statusComboBox.getItems().addAll("To Do", "In Progress", "Completed");
        statusComboBox.setValue("To Do");

        priorityComboBox.getItems().addAll("High", "Medium", "Low");
        priorityComboBox.setValue("Medium");
    }

    @FXML
    private void handleCreateNote() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String status = statusComboBox.getValue();
        String priorityText = priorityComboBox.getValue();

        if (title.isEmpty() || description.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }

        int priority = priorityText.equals("High") ? 1 : priorityText.equals("Medium") ? 2 : 3;

        User currentUser = SessionManager.getInstance().getCurrentUser();
        noteService.createNote(title, description, status, priority, currentUser);

        App.showDashboard();
    }

    @FXML
    private void handleCancel() {
        App.showDashboard();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
