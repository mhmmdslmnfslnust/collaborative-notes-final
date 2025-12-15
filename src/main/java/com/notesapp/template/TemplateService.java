package com.notesapp.template;

import com.notesapp.model.Note;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing and applying note templates.
 * Provides predefined templates and custom template creation.
 */
public class TemplateService {
    
    private static final List<NoteTemplate> PREDEFINED_TEMPLATES = new ArrayList<>();
    
    static {
        // Initialize predefined templates
        PREDEFINED_TEMPLATES.add(new NoteTemplate(
            "Daily Standup",
            "Standup - {{date}}",
            "What I did yesterday: {{yesterday}}\nWhat I'll do today: {{today}}\nBlockers: {{blockers}}",
            "To Do",
            "medium"
        ));
        
        PREDEFINED_TEMPLATES.add(new NoteTemplate(
            "Meeting Notes",
            "Meeting: {{topic}} - {{date}}",
            "Date: {{datetime}}\nAttendees: {{attendees}}\n\nAgenda:\n{{agenda}}\n\nNotes:\n{{notes}}\n\nAction Items:\n{{actions}}",
            "In Progress",
            "high"
        ));
        
        PREDEFINED_TEMPLATES.add(new NoteTemplate(
            "Bug Report",
            "Bug: {{bug_title}}",
            "Description: {{description}}\n\nSteps to Reproduce:\n{{steps}}\n\nExpected: {{expected}}\nActual: {{actual}}\n\nPriority: {{priority}}",
            "To Do",
            "high"
        ));
        
        PREDEFINED_TEMPLATES.add(new NoteTemplate(
            "Project Task",
            "Task: {{task_name}}",
            "Project: {{project}}\nAssigned to: {{username}}\nDue Date: {{due_date}}\n\nDescription:\n{{description}}\n\nRequirements:\n{{requirements}}",
            "To Do",
            "medium"
        ));
        
        PREDEFINED_TEMPLATES.add(new NoteTemplate(
            "Learning Notes",
            "{{topic}} - Study Notes",
            "Topic: {{topic}}\nDate: {{date}}\n\nKey Concepts:\n{{concepts}}\n\nExamples:\n{{examples}}\n\nQuestions:\n{{questions}}",
            "In Progress",
            "low"
        ));
    }
    
    /**
     * Get all predefined templates
     */
    public static List<NoteTemplate> getPredefinedTemplates() {
        return new ArrayList<>(PREDEFINED_TEMPLATES);
    }
    
    /**
     * Create a note from a template with custom placeholder values
     * 
     * @param template the template to use
     * @param context map of placeholder values
     * @param ownerId owner's ObjectId
     * @param ownerUsername owner's username
     * @return Note created from template
     */
    public static Note createNoteFromTemplate(NoteTemplate template, Map<String, String> context,
                                             ObjectId ownerId, String ownerUsername) {
        // Add username to context if not already present
        context.putIfAbsent("username", ownerUsername);
        
        // Process templates
        String title = TemplateEngine.process(template.getTitleTemplate(), context);
        String description = TemplateEngine.process(template.getDescriptionTemplate(), context);
        
        // Create note
        Note note = new Note(
            title,
            description,
            template.getStatus(),
            template.getPriorityValue(),
            ownerId,
            ownerUsername
        );
        
        return note;
    }
    
    /**
     * Create a note from a template with default context
     */
    public static Note createNoteFromTemplate(NoteTemplate template, 
                                             ObjectId ownerId, String ownerUsername) {
        return createNoteFromTemplate(template, new HashMap<>(), ownerId, ownerUsername);
    }
}
