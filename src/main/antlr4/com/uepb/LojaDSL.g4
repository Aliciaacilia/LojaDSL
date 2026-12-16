grammar LojaDSL;

// ===== Regras sintáticas (a estrutura dos comandos) =====

programa : comando+ EOF ;

comando : declaracao
        | atribuicao
        | condicional
        | repeticao
        | cmdCobrar
        | cmdAlerta
        ;

declaracao  : tipo ID '=' expressao ';' ;
atribuicao  : ID '=' expressao ';' ;
condicional : 'if' '(' expressao ')' bloco ('else' bloco)? ;
repeticao   : 'while' '(' expressao ')' bloco ;
cmdCobrar   : 'cobrar' '(' expressao ')' ';' ;
cmdAlerta   : 'alerta' '(' expressao ')' ';' ;

bloco : '{' comando* '}' ;

tipo : 'int' | 'float' | 'string' ;

expressao : expressao op=('*'|'/') expressao
          | expressao op=('+'|'-') expressao
          | expressao op=('>'|'<'|'>='|'<='|'=='|'!=') expressao
          | '(' expressao ')'
          | INT
          | FLOAT
          | STRING
          | ID
          ;

// ===== Regras léxicas (os tokens) =====

INT    : [0-9]+ ;
FLOAT  : [0-9]+ '.' [0-9]+ ;
STRING : '"' (~["\r\n])* '"' ;
ID     : [a-zA-Z_][a-zA-Z0-9_]* ;

COMENTARIO : '//' ~[\r\n]* -> skip ;
WS         : [ \t\r\n]+ -> skip ;