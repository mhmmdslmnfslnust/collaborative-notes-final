package com.notesapp.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.notesapp.database.DatabaseManager;
import com.notesapp.model.Note;
import com.notesapp.model.User;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NoteService {
    private final MongoCollection<Document> notesCollection;

    public NoteService() {
        this.notesCollection = DatabaseManager.getInstance().getNotesCollection();
    }

    public Note createNote(String title, String description, String status, 
                          int priority, User owner) {
        Note note = new Note(title, description, status, priority, owner.getId(), owner.getUsername());
        
        Document noteDoc = new Document()
                .append("title", title)
                .append("description", description)
                .append("status", status)
                .append("priority", priority)
                .append("ownerId", owner.getId())
                .append("ownerUsername", owner.getUsername())
                .append("collaboratorUserIds", new ArrayList<>())
                .append("createdAt", note.getCreatedAt())
                .append("updatedAt", note.getUpdatedAt());

        notesCollection.insertOne(noteDoc);
        note.setId(noteDoc.getObjectId("_id"));
        
        return note;
    }

    public List<Note> getUserNotes(User user) {
        List<Note> notes = new ArrayList<>();
        
        // Get notes owned by user or where user is a collaborator
        List<Document> noteDocs = notesCollection.find(
            Filters.or(
                Filters.eq("ownerId", user.getId()),
                Filters.in("collaboratorUserIds", user.getSharingCode())
            )
        ).sort(Sorts.ascending("priority")).into(new ArrayList<>());

        for (Document doc : noteDocs) {
            notes.add(documentToNote(doc));
        }

        return notes;
    }

    public boolean updateNote(ObjectId noteId, String title, String description, 
                            String status, int priority) {
        Document update = new Document()
                .append("title", title)
                .append("description", description)
                .append("status", status)
                .append("priority", priority)
                .append("updatedAt", new Date());

        notesCollection.updateOne(
            Filters.eq("_id", noteId),
            new Document("$set", update)
        );
        return true;
    }

    public boolean deleteNote(ObjectId noteId, User user) {
        Document noteDoc = notesCollection.find(Filters.eq("_id", noteId)).first();
        if (noteDoc == null) {
            return false;
        }

        // Only owner can delete
        ObjectId ownerId = noteDoc.getObjectId("ownerId");
        if (!ownerId.equals(user.getId())) {
            return false;
        }

        notesCollection.deleteOne(Filters.eq("_id", noteId));
        return true;
    }

    public boolean addCollaborator(ObjectId noteId, String sharingCode, User currentUser) {
        Document noteDoc = notesCollection.find(Filters.eq("_id", noteId)).first();
        if (noteDoc == null) {
            return false;
        }

        // Only owner can add collaborators
        ObjectId ownerId = noteDoc.getObjectId("ownerId");
        if (!ownerId.equals(currentUser.getId())) {
            return false;
        }

        return addCollaboratorInternal(noteId, sharingCode);
    }

    /**
     * Internal method to add collaborator without owner check
     * Used when accepting invitations
     */
    public boolean addCollaboratorInternal(ObjectId noteId, String sharingCode) {
        Document noteDoc = notesCollection.find(Filters.eq("_id", noteId)).first();
        if (noteDoc == null) {
            return false;
        }

        @SuppressWarnings("unchecked")
        List<String> collaborators = (List<String>) noteDoc.get("collaboratorUserIds");
        if (collaborators == null) {
            collaborators = new ArrayList<>();
        }

        if (!collaborators.contains(sharingCode)) {
            collaborators.add(sharingCode);
            notesCollection.updateOne(
                Filters.eq("_id", noteId),
                new Document("$set", new Document("collaboratorUserIds", collaborators))
            );
            return true;
        }

        return false; // Already a collaborator
    }

    public boolean removeCollaborator(ObjectId noteId, String sharingCode) {
        Document noteDoc = notesCollection.find(Filters.eq("_id", noteId)).first();
        if (noteDoc == null) {
            return false;
        }

        @SuppressWarnings("unchecked")
        List<String> collaborators = (List<String>) noteDoc.get("collaboratorUserIds");
        if (collaborators != null && collaborators.contains(sharingCode)) {
            collaborators.remove(sharingCode);
            notesCollection.updateOne(
                Filters.eq("_id", noteId),
                new Document("$set", new Document("collaboratorUserIds", collaborators))
            );
            return true;
        }

        return false;
    }

    public Note getNoteById(ObjectId noteId) {
        Document noteDoc = notesCollection.find(Filters.eq("_id", noteId)).first();
        if (noteDoc == null) {
            return null;
        }
        return documentToNote(noteDoc);
    }

    private Note documentToNote(Document doc) {
        Note note = new Note();
        note.setId(doc.getObjectId("_id"));
        note.setTitle(doc.getString("title"));
        note.setDescription(doc.getString("description"));
        note.setStatus(doc.getString("status"));
        note.setPriority(doc.getInteger("priority", 2));
        note.setOwnerId(doc.getObjectId("ownerId"));
        note.setOwnerUsername(doc.getString("ownerUsername"));
        
        @SuppressWarnings("unchecked")
        List<String> collaborators = (List<String>) doc.get("collaboratorUserIds");
        note.setCollaboratorUserIds(collaborators != null ? collaborators : new ArrayList<>());
        
        note.setCreatedAt(doc.getDate("createdAt"));
        note.setUpdatedAt(doc.getDate("updatedAt"));
        
        return note;
    }
}
