package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.Note;
import com.notesapp.model.User;
import com.notesapp.service.AuthService;
import com.notesapp.service.NoteService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

import java.text.SimpleDateFormat;
import java.util.Optional;

public class ViewNoteController {
    @FXML
    private Text titleLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label priorityLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ListView<String> collaboratorsListView;
    @FXML
    private Button addCollaboratorButton;

    private Note currentNote;
    private final NoteService noteService = new NoteService();
    private final AuthService authService = new AuthService();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");

    public void setNote(Note note) {
        this.currentNote = note;
        loadNoteDetails();
    }

    private void loadNoteDetails() {
        titleLabel.setText(currentNote.getTitle());
        statusLabel.setText(currentNote.getStatus());
        priorityLabel.setText(currentNote.getPriorityText());
        dateLabel.setText("Created: " + dateFormat.format(currentNote.getCreatedAt()));
        descriptionArea.setText(currentNote.getDescription());

        // Only owner can add collaborators
        User currentUser = SessionManager.getInstance().getCurrentUser();
        boolean isOwner = currentNote.getOwnerId().equals(currentUser.getId());
        addCollaboratorButton.setVisible(isOwner);
        addCollaboratorButton.setManaged(isOwner);

        loadCollaborators();
    }

    private void loadCollaborators() {
        collaboratorsListView.getItems().clear();
        
        User owner = authService.getUserBySharingCode(
            authService.generateSharingCode() // This is just to get owner info
        );
        collaboratorsListView.getItems().add("👤 " + currentNote.getOwnerUsername() + " (Owner)");

        for (String sharingCode : currentNote.getCollaboratorUserIds()) {
            User collaborator = authService.getUserBySharingCode(sharingCode);
            if (collaborator != null) {
                String displayText = "👥 " + collaborator.getUsername();
                
                // Allow users to remove themselves
                User currentUser = SessionManager.getInstance().getCurrentUser();
                if (collaborator.getId().equals(currentUser.getId())) {
                    displayText += " (You) - Click to remove";
                }
                
                collaboratorsListView.getItems().add(displayText);
            }
        }

        // Add context menu for removing collaborators
        collaboratorsListView.setCellFactory(lv -> {
            ListCell<String> cell = new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                }
            };

            cell.setOnMouseClicked(event -> {
                if (!cell.isEmpty() && cell.getItem().contains("(You)")) {
                    handleRemoveSelf();
                }
            });

            return cell;
        });
    }

    @FXML
    private void handleAddCollaborator() {
        // Create a choice dialog to select between email and sharing code
        ChoiceDialog<String> choiceDialog = new ChoiceDialog<>("Email", "Email", "Sharing Code");
        choiceDialog.setTitle("Add Collaborator");
        choiceDialog.setHeaderText("Choose how to add a collaborator");
        choiceDialog.setContentText("Method:");

        Optional<String> methodResult = choiceDialog.showAndWait();
        if (methodResult.isEmpty()) {
            return;
        }

        String method = methodResult.get();
        User currentUser = SessionManager.getInstance().getCurrentUser();

        if ("Email".equals(method)) {
            // Email invitation method
            TextInputDialog emailDialog = new TextInputDialog();
            emailDialog.setTitle("Add Collaborator via Email");
            emailDialog.setHeaderText("Send collaboration invitation");
            emailDialog.setContentText("Enter collaborator's email:");

            Optional<String> emailResult = emailDialog.showAndWait();
            emailResult.ifPresent(email -> {
                if (email.trim().isEmpty()) {
                    showAlert("Error", "Email cannot be empty");
                    return;
                }

                // Basic email validation
                if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    showAlert("Error", "Invalid email format");
                    return;
                }

                // Send invitation
                com.notesapp.service.InvitationService invitationService = 
                    new com.notesapp.service.InvitationService();
                boolean success = invitationService.sendInvitation(
                    currentNote.getId(), 
                    email.trim(), 
                    currentUser
                );

                if (success) {
                    showAlert("Success", 
                        "Invitation sent to " + email + "\n" +
                        "They will receive an email notification and can accept the invitation from their dashboard.");
                } else {
                    showAlert("Error", 
                        "Failed to send invitation. Please check:\n" +
                        "• Email exists in the system\n" +
                        "• User is not already a collaborator\n" +
                        "• No pending invitation exists");
                }
            });
        } else {
            // Sharing code method (existing functionality)
            TextInputDialog codeDialog = new TextInputDialog();
            codeDialog.setTitle("Add Collaborator via Sharing Code");
            codeDialog.setHeaderText("Add a collaborator to this note");
            codeDialog.setContentText("Enter sharing code:");

            Optional<String> codeResult = codeDialog.showAndWait();
            codeResult.ifPresent(sharingCode -> {
                if (sharingCode.equals(currentUser.getSharingCode())) {
                    showAlert("Error", "You cannot add yourself as a collaborator");
                    return;
                }

                User collaborator = authService.getUserBySharingCode(sharingCode);
                if (collaborator == null) {
                    showAlert("Error", "Invalid sharing code");
                    return;
                }

                boolean success = noteService.addCollaborator(currentNote.getId(), sharingCode, currentUser);
                if (success) {
                    currentNote = noteService.getNoteById(currentNote.getId());
                    loadCollaborators();
                    showAlert("Success", "Collaborator added successfully");
                } else {
                    showAlert("Error", "Failed to add collaborator");
                }
            });
        }
    }

    private void handleRemoveSelf() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Remove Yourself");
        alert.setHeaderText("Are you sure you want to remove yourself from this note?");
        alert.setContentText("You will no longer have access to this note.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            User currentUser = SessionManager.getInstance().getCurrentUser();
            boolean success = noteService.removeCollaborator(currentNote.getId(), currentUser.getSharingCode());
            
            if (success) {
                App.showDashboard();
            } else {
                showAlert("Error", "Failed to remove yourself");
            }
        }
    }

    @FXML
    private void handleEdit() {
        App.showEditNote(currentNote);
    }

    @FXML
    private void handleDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Note");
        alert.setHeaderText("Are you sure you want to delete this note?");
        alert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            User currentUser = SessionManager.getInstance().getCurrentUser();
            boolean success = noteService.deleteNote(currentNote.getId(), currentUser);
            
            if (success) {
                App.showDashboard();
            } else {
                showAlert("Error", "Only the owner can delete this note");
            }
        }
    }

    @FXML
    private void handleBack() {
        App.showDashboard();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
