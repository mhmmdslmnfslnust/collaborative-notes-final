package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.Note;
import com.notesapp.service.NoteService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class EditNoteController {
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

    private Note currentNote;
    private final NoteService noteService = new NoteService();

    @FXML
    public void initialize() {
        statusComboBox.getItems().addAll("To Do", "In Progress", "Completed");
        priorityComboBox.getItems().addAll("High", "Medium", "Low");
    }

    public void setNote(Note note) {
        this.currentNote = note;
        titleField.setText(note.getTitle());
        descriptionArea.setText(note.getDescription());
        statusComboBox.setValue(note.getStatus());
        priorityComboBox.setValue(note.getPriorityText());
    }

    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String status = statusComboBox.getValue();
        String priorityText = priorityComboBox.getValue();

        if (title.isEmpty() || description.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }

        int priority = priorityText.equals("High") ? 1 : priorityText.equals("Medium") ? 2 : 3;

        noteService.updateNote(currentNote.getId(), title, description, status, priority);
        
        // Refresh note and go back to view
        currentNote = noteService.getNoteById(currentNote.getId());
        App.showViewNote(currentNote);
    }

    @FXML
    private void handleCancel() {
        App.showViewNote(currentNote);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
