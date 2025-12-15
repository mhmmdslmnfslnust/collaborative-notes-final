package com.notesapp.template;

import java.util.Date;

/**
 * Represents a note template with placeholders.
 * This is an embedded DSL (Little Language) for creating reusable note structures.
 * 
 * Template syntax uses {{placeholder}} for variable substitution:
 * - {{date}} - Current date
 * - {{username}} - Current user's name
 * - {{time}} - Current time
 * - {{custom:name}} - Custom placeholder
 * 
 * Example:
 * Title: Meeting {{date}}
 * Description: Meeting with {{username}} at {{time}}
 * Status: To Do
 * Priority: high
 */
public class NoteTemplate {
    
    private String name;
    private String titleTemplate;
    private String descriptionTemplate;
    private String status;
    private String priority;
    
    public NoteTemplate(String name) {
        this.name = name;
        this.status = "To Do";
        this.priority = "medium";
    }
    
    public NoteTemplate(String name, String titleTemplate, String descriptionTemplate) {
        this.name = name;
        this.titleTemplate = titleTemplate;
        this.descriptionTemplate = descriptionTemplate;
        this.status = "To Do";
        this.priority = "medium";
    }
    
    public NoteTemplate(String name, String titleTemplate, String descriptionTemplate, 
                       String status, String priority) {
        this.name = name;
        this.titleTemplate = titleTemplate;
        this.descriptionTemplate = descriptionTemplate;
        this.status = status;
        this.priority = priority;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getTitleTemplate() {
        return titleTemplate;
    }
    
    public void setTitleTemplate(String titleTemplate) {
        this.titleTemplate = titleTemplate;
    }
    
    public String getDescriptionTemplate() {
        return descriptionTemplate;
    }
    
    public void setDescriptionTemplate(String descriptionTemplate) {
        this.descriptionTemplate = descriptionTemplate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    /**
     * Get priority as integer (1=High, 2=Medium, 3=Low)
     */
    public int getPriorityValue() {
        return switch (priority.toLowerCase()) {
            case "high" -> 1;
            case "medium" -> 2;
            case "low" -> 3;
            default -> 2;
        };
    }
}
