package com.notesapp.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.notesapp.database.DatabaseManager;
import com.notesapp.model.CollaborationInvitation;
import com.notesapp.model.Note;
import com.notesapp.model.User;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class InvitationService {
    private final MongoCollection<Document> invitationsCollection;
    private final MongoCollection<Document> usersCollection;
    private final NoteService noteService;
    private final EmailService emailService;

    public InvitationService() {
        this.invitationsCollection = DatabaseManager.getInstance().getCollaborationInvitationsCollection();
        this.usersCollection = DatabaseManager.getInstance().getUsersCollection();
        this.noteService = new NoteService();
        this.emailService = EmailService.getInstance();
    }

    /**
     * Send a collaboration invitation via email
     * @param noteId ID of the note to share
     * @param recipientEmail Email of the user to invite
     * @param sender User sending the invitation
     * @return true if invitation was created and email sent successfully
     */
    public boolean sendInvitation(ObjectId noteId, String recipientEmail, User sender) {
        // Check if note exists and sender is owner
        Note note = noteService.getNoteById(noteId);
        if (note == null || !note.getOwnerId().equals(sender.getId())) {
            System.err.println("Note not found or user is not the owner");
            return false;
        }

        // Check if recipient exists
        Document recipientDoc = usersCollection.find(Filters.eq("email", recipientEmail)).first();
        if (recipientDoc == null) {
            System.err.println("No user found with email: " + recipientEmail);
            return false;
        }

        // Check if user is inviting themselves
        if (recipientEmail.equalsIgnoreCase(sender.getEmail())) {
            System.err.println("Cannot invite yourself");
            return false;
        }

        // Check if recipient is already a collaborator (via sharing code)
        String recipientSharingCode = recipientDoc.getString("sharingCode");
        if (note.getCollaboratorUserIds().contains(recipientSharingCode)) {
            System.err.println("User is already a collaborator");
            return false;
        }

        // Check if there's already a pending invitation
        Document existingInvitation = invitationsCollection.find(
            Filters.and(
                Filters.eq("noteId", noteId),
                Filters.eq("recipientEmail", recipientEmail),
                Filters.eq("status", "pending")
            )
        ).first();

        if (existingInvitation != null) {
            System.err.println("Pending invitation already exists");
            return false;
        }

        // Create invitation
        CollaborationInvitation invitation = new CollaborationInvitation(
            noteId,
            note.getTitle(),
            sender.getId(),
            sender.getUsername(),
            sender.getEmail(),
            recipientEmail
        );

        Document invitationDoc = new Document()
                .append("noteId", invitation.getNoteId())
                .append("noteTitle", invitation.getNoteTitle())
                .append("senderId", invitation.getSenderId())
                .append("senderUsername", invitation.getSenderUsername())
                .append("senderEmail", invitation.getSenderEmail())
                .append("recipientEmail", invitation.getRecipientEmail())
                .append("status", invitation.getStatus())
                .append("createdAt", invitation.getCreatedAt())
                .append("respondedAt", invitation.getRespondedAt());

        invitationsCollection.insertOne(invitationDoc);
        invitation.setId(invitationDoc.getObjectId("_id"));

        // Send email notification
        boolean emailSent = emailService.sendInvitationEmail(
            recipientEmail,
            sender.getUsername(),
            note.getTitle(),
            invitation.getId().toHexString()
        );

        if (!emailSent) {
            System.err.println("Warning: Invitation created but email failed to send");
        }

        return true;
    }

    /**
     * Get pending invitations for a user
     * @param userEmail Email of the user
     * @return List of pending invitations
     */
    public List<CollaborationInvitation> getPendingInvitations(String userEmail) {
        List<CollaborationInvitation> invitations = new ArrayList<>();

        List<Document> docs = invitationsCollection.find(
            Filters.and(
                Filters.eq("recipientEmail", userEmail),
                Filters.eq("status", "pending")
            )
        ).into(new ArrayList<>());

        for (Document doc : docs) {
            invitations.add(documentToInvitation(doc));
        }

        return invitations;
    }

    /**
     * Accept a collaboration invitation
     * @param invitationId ID of the invitation
     * @param user User accepting the invitation
     * @return true if accepted successfully
     */
    public boolean acceptInvitation(ObjectId invitationId, User user) {
        Document invitationDoc = invitationsCollection.find(Filters.eq("_id", invitationId)).first();
        
        if (invitationDoc == null) {
            System.err.println("Invitation not found");
            return false;
        }

        // Verify this invitation is for the current user
        String recipientEmail = invitationDoc.getString("recipientEmail");
        if (!recipientEmail.equalsIgnoreCase(user.getEmail())) {
            System.err.println("Invitation is not for this user");
            return false;
        }

        // Verify invitation is still pending
        if (!"pending".equals(invitationDoc.getString("status"))) {
            System.err.println("Invitation is not pending");
            return false;
        }

        // Add user as collaborator to the note
        ObjectId noteId = invitationDoc.getObjectId("noteId");
        boolean added = noteService.addCollaboratorInternal(noteId, user.getSharingCode());

        if (added) {
            // Update invitation status
            invitationsCollection.updateOne(
                Filters.eq("_id", invitationId),
                new Document("$set", new Document()
                    .append("status", "accepted")
                    .append("respondedAt", new Date())
                )
            );
            return true;
        }

        return false;
    }

    /**
     * Reject a collaboration invitation
     * @param invitationId ID of the invitation
     * @param user User rejecting the invitation
     * @return true if rejected successfully
     */
    public boolean rejectInvitation(ObjectId invitationId, User user) {
        Document invitationDoc = invitationsCollection.find(Filters.eq("_id", invitationId)).first();
        
        if (invitationDoc == null) {
            System.err.println("Invitation not found");
            return false;
        }

        // Verify this invitation is for the current user
        String recipientEmail = invitationDoc.getString("recipientEmail");
        if (!recipientEmail.equalsIgnoreCase(user.getEmail())) {
            System.err.println("Invitation is not for this user");
            return false;
        }

        // Verify invitation is still pending
        if (!"pending".equals(invitationDoc.getString("status"))) {
            System.err.println("Invitation is not pending");
            return false;
        }

        // Update invitation status
        invitationsCollection.updateOne(
            Filters.eq("_id", invitationId),
            new Document("$set", new Document()
                .append("status", "rejected")
                .append("respondedAt", new Date())
            )
        );

        return true;
    }

    /**
     * Get all invitations sent by a user
     * @param userId ID of the user
     * @return List of sent invitations
     */
    public List<CollaborationInvitation> getSentInvitations(ObjectId userId) {
        List<CollaborationInvitation> invitations = new ArrayList<>();

        List<Document> docs = invitationsCollection.find(
            Filters.eq("senderId", userId)
        ).into(new ArrayList<>());

        for (Document doc : docs) {
            invitations.add(documentToInvitation(doc));
        }

        return invitations;
    }

    private CollaborationInvitation documentToInvitation(Document doc) {
        CollaborationInvitation invitation = new CollaborationInvitation();
        invitation.setId(doc.getObjectId("_id"));
        invitation.setNoteId(doc.getObjectId("noteId"));
        invitation.setNoteTitle(doc.getString("noteTitle"));
        invitation.setSenderId(doc.getObjectId("senderId"));
        invitation.setSenderUsername(doc.getString("senderUsername"));
        invitation.setSenderEmail(doc.getString("senderEmail"));
        invitation.setRecipientEmail(doc.getString("recipientEmail"));
        invitation.setStatus(doc.getString("status"));
        invitation.setCreatedAt(doc.getDate("createdAt"));
        invitation.setRespondedAt(doc.getDate("respondedAt"));
        return invitation;
    }
}
