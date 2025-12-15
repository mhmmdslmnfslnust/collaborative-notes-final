package com.notesapp.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.notesapp.database.DatabaseManager;
import com.notesapp.model.User;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Random;

public class AuthService {
    private final MongoCollection<Document> usersCollection;

    public AuthService() {
        this.usersCollection = DatabaseManager.getInstance().getUsersCollection();
    }

    public User signup(String username, String email, String password) {
        // Check if user already exists
        Document existingUser = usersCollection.find(Filters.eq("email", email)).first();
        if (existingUser != null) {
            return null; // User already exists
        }

        // Generate sharing code
        String sharingCode = generateSharingCode();
        
        // Hash password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // Create user document
        User user = new User(username, email, hashedPassword, sharingCode);
        Document userDoc = new Document()
                .append("username", username)
                .append("email", email)
                .append("passwordHash", hashedPassword)
                .append("sharingCode", sharingCode)
                .append("createdAt", user.getCreatedAt());

        usersCollection.insertOne(userDoc);
        user.setId(userDoc.getObjectId("_id"));
        
        return user;
    }

    public User login(String email, String password) {
        Document userDoc = usersCollection.find(Filters.eq("email", email)).first();
        
        if (userDoc == null) {
            return null; // User not found
        }

        String storedHash = userDoc.getString("passwordHash");
        if (!BCrypt.checkpw(password, storedHash)) {
            return null; // Invalid password
        }

        // Convert Document to User object
        User user = new User();
        user.setId(userDoc.getObjectId("_id"));
        user.setUsername(userDoc.getString("username"));
        user.setEmail(userDoc.getString("email"));
        user.setPasswordHash(storedHash);
        user.setSharingCode(userDoc.getString("sharingCode"));
        user.setCreatedAt(userDoc.getDate("createdAt"));

        return user;
    }

    public User getUserBySharingCode(String sharingCode) {
        Document userDoc = usersCollection.find(Filters.eq("sharingCode", sharingCode)).first();
        
        if (userDoc == null) {
            return null;
        }

        User user = new User();
        user.setId(userDoc.getObjectId("_id"));
        user.setUsername(userDoc.getString("username"));
        user.setEmail(userDoc.getString("email"));
        user.setPasswordHash(userDoc.getString("passwordHash"));
        user.setSharingCode(userDoc.getString("sharingCode"));
        user.setCreatedAt(userDoc.getDate("createdAt"));

        return user;
    }

    public boolean updateUser(ObjectId userId, String username, String newSharingCode) {
        Document update = new Document();
        if (username != null && !username.isEmpty()) {
            update.append("username", username);
        }
        if (newSharingCode != null && !newSharingCode.isEmpty()) {
            update.append("sharingCode", newSharingCode);
        }

        if (update.isEmpty()) {
            return false;
        }

        usersCollection.updateOne(
            Filters.eq("_id", userId),
            new Document("$set", update)
        );
        return true;
    }

    public String generateSharingCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < 8; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        // Ensure uniqueness
        if (usersCollection.find(Filters.eq("sharingCode", code.toString())).first() != null) {
            return generateSharingCode(); // Regenerate if collision
        }
        
        return code.toString();
    }
}
