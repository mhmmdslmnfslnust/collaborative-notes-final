package com.notesapp.search;

import com.notesapp.model.Note;
import com.notesapp.search.SearchCriteria.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Evaluates SearchCriteria against notes to filter them
 */
public class SearchEvaluator {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    
    /**
     * Filter notes based on search criteria
     * 
     * @param notes list of notes to filter
     * @param criteria search criteria to apply
     * @return filtered list of notes matching the criteria
     */
    public static List<Note> filter(List<Note> notes, SearchCriteria criteria) {
        return notes.stream()
                   .filter(note -> matches(note, criteria))
                   .collect(Collectors.toList());
    }
    
    /**
     * Check if a note matches the search criteria
     */
    private static boolean matches(Note note, SearchCriteria criteria) {
        if (criteria instanceof BinaryExpression binary) {
            boolean leftMatch = matches(note, binary.left());
            boolean rightMatch = matches(note, binary.right());
            
            return binary.operator() == LogicalOperator.AND ? 
                   leftMatch && rightMatch : 
                   leftMatch || rightMatch;
        }
        
        if (criteria instanceof FieldCondition field) {
            return matchesField(note, field);
        }
        
        return false;
    }
    
    /**
     * Check if a note matches a field condition
     */
    private static boolean matchesField(Note note, FieldCondition condition) {
        String value = condition.value().toLowerCase();
        
        return switch (condition.field()) {
            case TITLE -> note.getTitle().toLowerCase().contains(value);
            case DESCRIPTION -> note.getDescription().toLowerCase().contains(value);
            case STATUS -> note.getStatus().equalsIgnoreCase(value);
            case PRIORITY -> matchesPriority(note, value);
            case OWNER -> note.getOwnerUsername().toLowerCase().contains(value);
            case CREATED -> matchesDate(note, value);
            case COLLABORATORS -> matchesCollaborators(note, value);
        };
    }
    
    private static boolean matchesPriority(Note note, String value) {
        if (value.equals("high")) return note.getPriority() == 1;
        if (value.equals("medium")) return note.getPriority() == 2;
        if (value.equals("low")) return note.getPriority() == 3;
        
        try {
            int priorityNum = Integer.parseInt(value);
            return note.getPriority() == priorityNum;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private static boolean matchesDate(Note note, String value) {
        try {
            Date searchDate = DATE_FORMAT.parse(value);
            return note.getCreatedAt().equals(searchDate) || 
                   note.getCreatedAt().after(searchDate);
        } catch (ParseException e) {
            return false;
        }
    }
    
    private static boolean matchesCollaborators(Note note, String value) {
        try {
            int count = Integer.parseInt(value);
            return note.getCollaboratorUserIds().size() >= count;
        } catch (NumberFormatException e) {
            return note.getCollaboratorUserIds().contains(value);
        }
    }
}
