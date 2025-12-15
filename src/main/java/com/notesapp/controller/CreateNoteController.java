package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.User;
import com.notesapp.service.NoteService;
import com.notesapp.template.NoteTemplate;
import com.notesapp.template.TemplateEngine;
import com.notesapp.template.TemplateService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CreateNoteController {
    @FXML
    private ComboBox<String> templateComboBox;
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
        // Setup status dropdown
        statusComboBox.getItems().addAll("To Do", "In Progress", "Completed");
        statusComboBox.setValue("To Do");

        // Setup priority dropdown
        priorityComboBox.getItems().addAll("High", "Medium", "Low");
        priorityComboBox.setValue("Medium");

        // Setup template dropdown
        templateComboBox.getItems().add("None - Start from blank");
        for (NoteTemplate template : TemplateService.getPredefinedTemplates()) {
            templateComboBox.getItems().add(template.getName());
        }
        templateComboBox.setValue("None - Start from blank");
    }

    @FXML
    private void handleApplyTemplate() {
        String selectedTemplate = templateComboBox.getValue();
        
        if (selectedTemplate == null || selectedTemplate.equals("None - Start from blank")) {
            showError("Please select a template first");
            return;
        }

        // Find the template
        Optional<NoteTemplate> template = TemplateService.getPredefinedTemplates().stream()
            .filter(t -> t.getName().equals(selectedTemplate))
            .findFirst();

        if (template.isEmpty()) {
            showError("Template not found");
            return;
        }

        NoteTemplate noteTemplate = template.get();
        User currentUser = SessionManager.getInstance().getCurrentUser();
        
        // Create context with username
        Map<String, String> context = new HashMap<>();
        context.put("username", currentUser.getUsername());

        // Process template
        String title = TemplateEngine.process(noteTemplate.getTitleTemplate(), context);
        String description = TemplateEngine.process(noteTemplate.getDescriptionTemplate(), context);

        // Apply to fields
        titleField.setText(title);
        descriptionArea.setText(description);
        statusComboBox.setValue(noteTemplate.getStatus());
        
        // Set priority based on template
        String priorityText = noteTemplate.getPriority();
        if (priorityText.equalsIgnoreCase("high")) {
            priorityComboBox.setValue("High");
        } else if (priorityText.equalsIgnoreCase("medium")) {
            priorityComboBox.setValue("Medium");
        } else {
            priorityComboBox.setValue("Low");
        }

        errorLabel.setText("Template applied! You can now edit the fields.");
        errorLabel.setStyle("-fx-text-fill: #27ae60;");
        errorLabel.setVisible(true);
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
