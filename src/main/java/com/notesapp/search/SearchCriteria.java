package com.notesapp.search;

/**
 * Abstract Syntax Tree for search queries.
 * Represents a parsed search query as a recursive data type.
 */
public interface SearchCriteria {
    
    /**
     * Logical operator combining multiple conditions
     */
    enum LogicalOperator {
        AND, OR
    }
    
    /**
     * Field names that can be searched
     */
    enum Field {
        TITLE, DESCRIPTION, STATUS, PRIORITY, OWNER, CREATED, COLLABORATORS
    }
    
    /**
     * Binary expression combining two criteria with a logical operator
     */
    record BinaryExpression(SearchCriteria left, LogicalOperator operator, SearchCriteria right) 
            implements SearchCriteria {}
    
    /**
     * Single field condition (e.g., title:"CS")
     */
    record FieldCondition(Field field, String value) implements SearchCriteria {}
}
