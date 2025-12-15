package com.notesapp.search;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

/**
 * Parser for note search queries using ANTLR4.
 * Converts query strings into SearchCriteria AST.
 * 
 * Example queries:
 * - title:"CS" AND priority:high
 * - status:completed OR (priority:high AND owner:me)
 * - created:>2024-01-01
 */
public class SearchQueryParser {
    
    /**
     * Parse a search query string into SearchCriteria AST
     * 
     * @param queryString the search query to parse
     * @return SearchCriteria AST representing the query
     * @throws SearchQueryException if the query is malformed
     */
    public static SearchCriteria parse(String queryString) throws SearchQueryException {
        try {
            // Create character stream from input
            CharStream input = CharStreams.fromString(queryString);
            
            // Create lexer
            NoteSearchLexer lexer = new NoteSearchLexer(input);
            lexer.removeErrorListeners();
            lexer.addErrorListener(new ThrowingErrorListener());
            
            // Create token stream
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            
            // Create parser
            NoteSearchParser parser = new NoteSearchParser(tokens);
            parser.removeErrorListeners();
            parser.addErrorListener(new ThrowingErrorListener());
            
            // Parse the query
            ParseTree tree = parser.root();
            
            // Build AST from parse tree
            SearchCriteriaBuilder builder = new SearchCriteriaBuilder();
            return builder.visit(tree);
            
        } catch (Exception e) {
            throw new SearchQueryException("Failed to parse query: " + e.getMessage(), e);
        }
    }
    
    /**
     * Custom error listener that throws exceptions instead of printing to console
     */
    private static class ThrowingErrorListener extends BaseErrorListener {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                               int line, int charPositionInLine,
                               String msg, RecognitionException e) {
            String error = String.format("Syntax error at line %d:%d - %s", 
                                        line, charPositionInLine, msg);
            throw new SearchQueryException(error, e);
        }
    }
}
