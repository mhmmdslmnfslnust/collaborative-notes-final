grammar NoteSearch;

// Parser Rules
root
    : query EOF
    ;

query
    : condition (logicalOp condition)*
    ;

condition
    : field COLON value
    | LPAREN query RPAREN
    ;

logicalOp
    : AND
    | OR
    ;

field
    : TITLE
    | DESCRIPTION
    | STATUS
    | PRIORITY
    | OWNER
    | CREATED
    | COLLABORATORS
    ;

value
    : STRING
    | NUMBER
    | DATE
    | WORD
    ;

// Lexer Rules
AND         : 'AND' ;
OR          : 'OR' ;
TITLE       : 'title' ;
DESCRIPTION : 'description' ;
STATUS      : 'status' ;
PRIORITY    : 'priority' ;
OWNER       : 'owner' ;
CREATED     : 'created' ;
COLLABORATORS : 'collaborators' ;

COLON       : ':' ;
LPAREN      : '(' ;
RPAREN      : ')' ;

STRING
    : '"' (~["\r\n])* '"'
    ;

DATE
    : [0-9][0-9][0-9][0-9] '-' [0-9][0-9] '-' [0-9][0-9]
    ;

NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

WORD
    : [a-zA-Z0-9_]+
    ;

WS
    : [ \t\r\n]+ -> skip
    ;
