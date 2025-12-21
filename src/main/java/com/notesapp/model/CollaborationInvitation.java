package com.notesapp.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class CollaborationInvitation {
    private ObjectId id;
    private ObjectId noteId;
    private String noteTitle;
    private ObjectId senderId;
    private String senderUsername;
    private String senderEmail;
    private String recipientEmail;
    private String status; // "pending", "accepted", "rejected"
    private Date createdAt;
    private Date respondedAt;

    public CollaborationInvitation() {
        this.status = "pending";
        this.createdAt = new Date();
    }

    public CollaborationInvitation(ObjectId noteId, String noteTitle, ObjectId senderId, 
                                  String senderUsername, String senderEmail, String recipientEmail) {
        this.noteId = noteId;
        this.noteTitle = noteTitle;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.senderEmail = senderEmail;
        this.recipientEmail = recipientEmail;
        this.status = "pending";
        this.createdAt = new Date();
    }

    // Getters and Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public ObjectId getNoteId() {
        return noteId;
    }

    public void setNoteId(ObjectId noteId) {
        this.noteId = noteId;
    }

    public String getNoteTitle() {
        return noteTitle;
    }

    public void setNoteTitle(String noteTitle) {
        this.noteTitle = noteTitle;
    }

    public ObjectId getSenderId() {
        return senderId;
    }

    public void setSenderId(ObjectId senderId) {
        this.senderId = senderId;
    }

    public String getSenderUsername() {
        return senderUsername;
    }

    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(Date respondedAt) {
        this.respondedAt = respondedAt;
    }
}
