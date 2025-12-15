# Collaborative Notes Application

A JavaFX desktop application for creating and managing collaborative notes with MongoDB backend.

## Features
- User authentication (signup/login)
- Create, edit, and delete notes
- Share notes with other users via sharing codes
- Priority-based note organization
- User profile management
- Private sharing codes (regeneratable)

## Prerequisites
- Java 17 or higher
- MongoDB installed and running locally (default: mongodb://localhost:27017)
- Maven

## Running the Application
1. Start MongoDB server
2. Run: `mvn clean javafx:run`

## Database
- Database: `notesapp_db`
- Collections: `users`, `notes`

## Default MongoDB Connection
- Host: localhost
- Port: 27017
- Database: notesapp_db
