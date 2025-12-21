module com.notesapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.mongodb.driver.sync.client;
    requires org.mongodb.bson;
    requires org.mongodb.driver.core;
    requires jbcrypt;
    requires org.antlr.antlr4.runtime;
    requires java.mail;

    opens com.notesapp to javafx.fxml;
    opens com.notesapp.controller to javafx.fxml;
    
    exports com.notesapp;
    exports com.notesapp.controller;
    exports com.notesapp.model;
    exports com.notesapp.service;
    exports com.notesapp.search;
    exports com.notesapp.template;
}
