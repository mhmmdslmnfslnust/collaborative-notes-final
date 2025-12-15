package com.notesapp;

import com.notesapp.controller.EditNoteController;
import com.notesapp.controller.ViewNoteController;
import com.notesapp.database.DatabaseManager;
import com.notesapp.model.Note;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    private static Stage primaryStage;
    private static Scene mainScene;
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 650;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Collaborative Notes");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        
        showLogin();
        
        primaryStage.setOnCloseRequest(e -> {
            DatabaseManager.getInstance().close();
        });
    }

    public static void showLogin() {
        loadScene("fxml/login.fxml", "Login", 450, 550);
    }

    public static void showSignup() {
        loadScene("fxml/signup.fxml", "Sign Up", 450, 650);
    }

    public static void showDashboard() {
        loadScene("fxml/dashboard.fxml", "Dashboard", WINDOW_WIDTH, WINDOW_HEIGHT);
    }

    public static void showCreateNote() {
        loadScene("fxml/create-note.fxml", "Create Note", 700, 600);
    }

    public static void showSettings() {
        loadScene("fxml/settings.fxml", "Settings", 600, 550);
    }

    public static void showViewNote(Note note) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/view-note.fxml"));
            Parent root = loader.load();
            
            ViewNoteController controller = loader.getController();
            controller.setNote(note);
            
            if (mainScene == null) {
                mainScene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
                mainScene.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());
                primaryStage.setScene(mainScene);
            } else {
                mainScene.setRoot(root);
            }
            
            primaryStage.setTitle("View Note");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load view-note.fxml");
        }
    }

    public static void showEditNote(Note note) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/fxml/edit-note.fxml"));
            Parent root = loader.load();
            
            EditNoteController controller = loader.getController();
            controller.setNote(note);
            
            if (mainScene == null) {
                mainScene = new Scene(root, 700, 600);
                mainScene.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());
                primaryStage.setScene(mainScene);
            } else {
                mainScene.setRoot(root);
            }
            
            primaryStage.setTitle("Edit Note");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load edit-note.fxml");
        }
    }

    private static void loadScene(String fxmlPath, String title, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/" + fxmlPath));
            Parent root = loader.load();
            
            if (mainScene == null) {
                mainScene = new Scene(root, width, height);
                mainScene.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());
                primaryStage.setScene(mainScene);
                primaryStage.centerOnScreen();
                primaryStage.show();
            } else {
                mainScene.setRoot(root);
            }
            
            primaryStage.setTitle(title + " - Collaborative Notes");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load FXML: " + fxmlPath);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
