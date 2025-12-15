package com.notesapp.controller;

import com.notesapp.App;
import com.notesapp.model.Note;
import com.notesapp.model.User;
import com.notesapp.search.SearchCriteria;
import com.notesapp.search.SearchEvaluator;
import com.notesapp.search.SearchQueryException;
import com.notesapp.search.SearchQueryParser;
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

    private final NoteService noteService = new NoteService();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
    private String currentSearchQuery = null;

    @FXML
    public void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        usernameLabel.setText("Welcome, " + currentUser.getUsername());

        filterComboBox.getItems().addAll("All", "To Do", "In Progress", "Completed");
        filterComboBox.setValue("All");
        filterComboBox.setOnAction(e -> loadNotes());

        loadNotes();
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
        loadNotes();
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
