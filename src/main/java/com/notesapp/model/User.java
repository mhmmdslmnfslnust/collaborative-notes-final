package com.notesapp.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class User {
    private ObjectId id;
    private String username;
    private String email;
    private String passwordHash;
    private String sharingCode;
    private Date createdAt;

    public User() {
        this.createdAt = new Date();
    }

    public User(String username, String email, String passwordHash, String sharingCode) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.sharingCode = sharingCode;
        this.createdAt = new Date();
    }

    // Getters and Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSharingCode() {
        return sharingCode;
    }

    public void setSharingCode(String sharingCode) {
        this.sharingCode = sharingCode;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
