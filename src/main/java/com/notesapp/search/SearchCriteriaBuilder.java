package com.notesapp.search;

import com.notesapp.search.SearchCriteria.*;

/**
 * Visitor that builds SearchCriteria AST from ANTLR parse tree
 */
public class SearchCriteriaBuilder extends NoteSearchBaseVisitor<SearchCriteria> {
    
    @Override
    public SearchCriteria visitRoot(NoteSearchParser.RootContext ctx) {
        return visit(ctx.query());
    }
    
    @Override
    public SearchCriteria visitQuery(NoteSearchParser.QueryContext ctx) {
        // First condition
        SearchCriteria result = visit(ctx.condition(0));
        
        // Chain additional conditions with logical operators
        for (int i = 1; i < ctx.condition().size(); i++) {
            LogicalOperator op = ctx.logicalOp(i-1).AND() != null ? 
                                 LogicalOperator.AND : LogicalOperator.OR;
            SearchCriteria right = visit(ctx.condition(i));
            result = new BinaryExpression(result, op, right);
        }
        
        return result;
    }
    
    @Override
    public SearchCriteria visitCondition(NoteSearchParser.ConditionContext ctx) {
        // Parenthesized query
        if (ctx.query() != null) {
            return visit(ctx.query());
        }
        
        // Field condition
        Field field = parseField(ctx.field());
        String value = parseValue(ctx.value());
        return new FieldCondition(field, value);
    }
    
    private Field parseField(NoteSearchParser.FieldContext ctx) {
        if (ctx.TITLE() != null) return Field.TITLE;
        if (ctx.DESCRIPTION() != null) return Field.DESCRIPTION;
        if (ctx.STATUS() != null) return Field.STATUS;
        if (ctx.PRIORITY() != null) return Field.PRIORITY;
        if (ctx.OWNER() != null) return Field.OWNER;
        if (ctx.CREATED() != null) return Field.CREATED;
        if (ctx.COLLABORATORS() != null) return Field.COLLABORATORS;
        throw new SearchQueryException("Unknown field: " + ctx.getText());
    }
    
    private String parseValue(NoteSearchParser.ValueContext ctx) {
        String text = ctx.getText();
        
        // Remove quotes from STRING tokens
        if (ctx.STRING() != null) {
            return text.substring(1, text.length() - 1);
        }
        
        return text;
    }
}
