package com.notesapp.model;

import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Note {
    private ObjectId id;
    private String title;
    private String description;
    private String status; // "To Do", "In Progress", "Completed"
    private int priority; // 1 (High), 2 (Medium), 3 (Low)
    private ObjectId ownerId;
    private String ownerUsername;
    private List<String> collaboratorUserIds; // User sharing codes
    private Date createdAt;
    private Date updatedAt;

    public Note() {
        this.collaboratorUserIds = new ArrayList<>();
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.status = "To Do";
        this.priority = 2; // Default medium priority
    }

    public Note(String title, String description, String status, int priority, 
                ObjectId ownerId, String ownerUsername) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.ownerId = ownerId;
        this.ownerUsername = ownerUsername;
        this.collaboratorUserIds = new ArrayList<>();
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Getters and Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public ObjectId getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(ObjectId ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public List<String> getCollaboratorUserIds() {
        return collaboratorUserIds;
    }

    public void setCollaboratorUserIds(List<String> collaboratorUserIds) {
        this.collaboratorUserIds = collaboratorUserIds;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPriorityText() {
        switch (priority) {
            case 1: return "High";
            case 2: return "Medium";
            case 3: return "Low";
            default: return "Medium";
        }
    }
}
