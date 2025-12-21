package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.CollaborationInvitation;
import com.notesapp.model.Note;
import com.notesapp.model.User;
import com.notesapp.search.SearchCriteria;
import com.notesapp.search.SearchEvaluator;
import com.notesapp.search.SearchQueryException;
import com.notesapp.search.SearchQueryParser;
import com.notesapp.service.InvitationService;
import com.notesapp.service.NoteService;
import com.notesapp.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardController {
    @FXML
    private Label usernameLabel;
    @FXML
    private VBox notesContainer;
    @FXML
    private ComboBox<String> filterComboBox;
    @FXML
    private TextField searchField;
    @FXML
    private Button invitationsButton;

    private final NoteService noteService = new NoteService();
    private final InvitationService invitationService = new InvitationService();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
    private String currentSearchQuery = null;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        usernameLabel.setText("Welcome, " + currentUser.getUsername());

        filterComboBox.getItems().addAll("All", "To Do", "In Progress", "Completed");
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> loadNotes());

        updateInvitationsButton();
        loadNotes();
    }

    private void updateInvitationsButton() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<CollaborationInvitation> pendingInvitations = 
            invitationService.getPendingInvitations(currentUser.getEmail());
        
        if (!pendingInvitations.isEmpty()) {
            invitationsButton.setText("📨 Invitations (" + pendingInvitations.size() + ")");
            invitationsButton.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white;");
        } else {
            invitationsButton.setText("📨 Invitations");
            invitationsButton.setStyle("");
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        
        if (query.isEmpty()) {
            currentSearchQuery = null;
            loadNotes();
            return;
        }

        try {
            SearchQueryParser parser = new SearchQueryParser();
            SearchCriteria criteria = parser.parse(query);
            currentSearchQuery = query;
            loadNotes();
        } catch (SearchQueryException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Search Error");
            alert.setHeaderText("Invalid search syntax");
            alert.setContentText(e.getMessage() + "\n\nExamples:\n" +
                "title:\"Project\"\n" +
                "priority:high\n" +
                "status:\"To Do\" AND priority:high\n" +
                "(title:\"Meeting\" OR title:\"Discussion\") AND priority:high");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        currentSearchQuery = null;
        loadNotes();
    }

    private void loadNotes() {
        notesContainer.getChildren().clear();
        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<Note> notes = noteService.getUserNotes(currentUser);

        String filter = filterComboBox.getValue();
        
        // Apply status filter
        List<Note> filteredNotes = notes.stream()
            .filter(note -> filter.equals("All") || note.getStatus().equals(filter))
            .collect(Collectors.toList());

        // Apply search filter if query exists
        if (currentSearchQuery != null && !currentSearchQuery.trim().isEmpty()) {
            try {
                SearchQueryParser parser = new SearchQueryParser();
                SearchCriteria criteria = parser.parse(currentSearchQuery);
                
                filteredNotes = SearchEvaluator.filter(filteredNotes, criteria);
            } catch (SearchQueryException e) {
                // Already handled in handleSearch
            }
        }

        // Display notes
        for (Note note : filteredNotes) {
            notesContainer.getChildren().add(createNoteCard(note));
        }

        if (notesContainer.getChildren().isEmpty()) {
            String message = currentSearchQuery != null 
                ? "No notes found matching your search. Try a different query."
                : "No notes found. Create your first note!";
            Label emptyLabel = new Label(message);
            emptyLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 14px;");
            notesContainer.getChildren().add(emptyLabel);
        }
    }

    private VBox createNoteCard(Note note) {
        VBox card = new VBox(10);
        card.getStyleClass().add("note-card");
        card.setPadding(new Insets(15));

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Text title = new Text(note.getTitle());
        title.getStyleClass().add("note-card-title");

        Label priorityLabel = new Label(note.getPriorityText());
        priorityLabel.getStyleClass().add("priority-badge-" + note.getPriority());

        Label statusLabel = new Label(note.getStatus());
        statusLabel.getStyleClass().add("status-badge");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewButton = new Button("View");
        viewButton.getStyleClass().add("small-button");
        viewButton.setOnAction(e -> App.showViewNote(note));

        topRow.getChildren().addAll(title, spacer, priorityLabel, statusLabel, viewButton);

        Text description = new Text(note.getDescription().length() > 100 
            ? note.getDescription().substring(0, 100) + "..." 
            : note.getDescription());
        description.getStyleClass().add("note-card-description");

        HBox bottomRow = new HBox(10);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label dateLabel = new Label("Created: " + dateFormat.format(note.getCreatedAt()));
        dateLabel.getStyleClass().add("date-label");

        Label ownerLabel = new Label(note.getOwnerId().equals(SessionManager.getInstance().getCurrentUser().getId()) 
            ? "Owner" : "Shared with you");
        ownerLabel.getStyleClass().add("owner-label");

        if (!note.getCollaboratorUserIds().isEmpty()) {
            Label collabLabel = new Label("👥 " + note.getCollaboratorUserIds().size() + " collaborators");
            collabLabel.getStyleClass().add("collab-label");
            bottomRow.getChildren().addAll(dateLabel, ownerLabel, collabLabel);
        } else {
            bottomRow.getChildren().addAll(dateLabel, ownerLabel);
        }

        card.getChildren().addAll(topRow, description, bottomRow);
        return card;
    }

    @FXML
    private void handleCreateNote() {
        App.showCreateNote();
    }

    @FXML
    private void handleRefresh() {
        updateInvitationsButton();
        loadNotes();
    }

    @FXML
    private void handleInvitations() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        List<CollaborationInvitation> pendingInvitations = 
            invitationService.getPendingInvitations(currentUser.getEmail());

        if (pendingInvitations.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Invitations");
            alert.setHeaderText(null);
            alert.setContentText("You don't have any pending collaboration invitations.");
            alert.showAndWait();
            return;
        }

        // Create dialog to show invitations
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Collaboration Invitations");
        dialog.setHeaderText("You have " + pendingInvitations.size() + " pending invitation(s)");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(500);

        for (CollaborationInvitation invitation : pendingInvitations) {
            VBox invCard = new VBox(10);
            invCard.setStyle("-fx-border-color: #ddd; -fx-border-width: 1; " +
                           "-fx-padding: 15; -fx-background-color: #f9f9f9; " +
                           "-fx-border-radius: 5; -fx-background-radius: 5;");

            Label noteTitle = new Label("📝 " + invitation.getNoteTitle());
            noteTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            Label sender = new Label("From: " + invitation.getSenderUsername() + 
                                   " (" + invitation.getSenderEmail() + ")");
            sender.setStyle("-fx-text-fill: #666;");

            Label date = new Label("Sent: " + dateFormat.format(invitation.getCreatedAt()));
            date.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

            HBox buttons = new HBox(10);
            Button acceptBtn = new Button("✓ Accept");
            acceptBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
            acceptBtn.setOnAction(e -> {
                boolean success = invitationService.acceptInvitation(invitation.getId(), currentUser);
                if (success) {
                    dialog.close();
                    loadNotes();
                    updateInvitationsButton();
                    showAlert("Success", "Invitation accepted! The note has been added to your dashboard.");
                } else {
                    showAlert("Error", "Failed to accept invitation");
                }
            });

            Button rejectBtn = new Button("✗ Reject");
            rejectBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
            rejectBtn.setOnAction(e -> {
                boolean success = invitationService.rejectInvitation(invitation.getId(), currentUser);
                if (success) {
                    dialog.close();
                    updateInvitationsButton();
                    showAlert("Success", "Invitation rejected");
                } else {
                    showAlert("Error", "Failed to reject invitation");
                }
            });

            buttons.getChildren().addAll(acceptBtn, rejectBtn);
            invCard.getChildren().addAll(noteTitle, sender, date, buttons);
            content.getChildren().add(invCard);
        }

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
        
        updateInvitationsButton();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleSettings() {
        App.showSettings();
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        App.showLogin();
    }
}
