/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.compilation;

import java.util.ArrayList;
import java.util.List;

public class SyntaxAnalyzer {
    private List<Token> tokens;
    private int position;
    private List<CompilationError> errors;
    private StringBuilder parseTree;
    private int indentLevel;
    
    public SyntaxAnalyzer(List<Token> tokens) {
        this.tokens = tokens;
        this.position = 0;
        this.errors = new ArrayList<>();
        this.parseTree = new StringBuilder();
        this.indentLevel = 0;
    }
    
    public List<CompilationError> getErrors() {
        return errors;
    }
    
    public String getParseTree() {
        return parseTree.toString();
    }
    
    public void analyze() {
        addToTree("Programme");
        indentLevel++;
        parseProgram();
        indentLevel--;
    }
    
    // Programme ::= (Declaration | Affectation | DoWhile | If | PersonalKeyword)*
    private void parseProgram() {
        while (position < tokens.size()) {
            Token token = currentToken();
            
            if (token.getType() == TokenType.KEYWORD_VAR) {
                parseDeclaration();
            } else if (token.getType() == TokenType.IDENTIFIER) {
                parseAffectation();
            } else if (token.getType() == TokenType.KEYWORD_DO) {
                parseDoWhile();
            } else if (token.getType() == TokenType.KEYWORD_IF) {
                parseIf();
            } else if (token.getType() == TokenType.KEYWORD_MERSEL || 
                       token.getType() == TokenType.KEYWORD_MELISSA) {
                addToTree("Mot-clé personnalisé: " + token.getValue());
                advance();
            } else {
                addError("Instruction inattendue: " + token.getValue());
                advance();
            }
        }
    }
    
    // Declaration ::= var IDENTIFIER = Expression ;
    private void parseDeclaration() {
        addToTree("Déclaration de variable");
        indentLevel++;
        
        match(TokenType.KEYWORD_VAR);
        
        if (currentToken() != null && currentToken().getType() == TokenType.IDENTIFIER) {
            addToTree("Variable: " + currentToken().getValue());
            advance();
        } else {
            addError("Identifiant attendu après 'var'");
        }
        
        match(TokenType.OP_ASSIGN);
        parseExpression();
        match(TokenType.DELIMITER_SEMICOLON);
        
        indentLevel--;
    }
    
    // Affectation ::= IDENTIFIER = Expression ;
    private void parseAffectation() {
        addToTree("Affectation");
        indentLevel++;
        
        if (currentToken() != null && currentToken().getType() == TokenType.IDENTIFIER) {
            addToTree("Variable: " + currentToken().getValue());
            advance();
        }
        
        // Gestion de l'incrémentation/décrémentation
        if (currentToken() != null && 
            (currentToken().getType() == TokenType.OP_INCREMENT || 
             currentToken().getType() == TokenType.OP_DECREMENT)) {
            addToTree("Opérateur: " + currentToken().getValue());
            advance();
            match(TokenType.DELIMITER_SEMICOLON);
        } else {
            match(TokenType.OP_ASSIGN);
            parseExpression();
            match(TokenType.DELIMITER_SEMICOLON);
        }
        
        indentLevel--;
    }
    
    // DoWhile ::= do { Instructions } while ( Condition ) ;
    private void parseDoWhile() {
        addToTree("Instruction Do-While");
        indentLevel++;
        
        match(TokenType.KEYWORD_DO);
        match(TokenType.DELIMITER_LBRACE);
        
        addToTree("Corps du Do");
        indentLevel++;
        
        // Instructions dans le corps du do
        while (currentToken() != null && 
               currentToken().getType() != TokenType.DELIMITER_RBRACE) {
            Token token = currentToken();
            
            if (token.getType() == TokenType.KEYWORD_VAR) {
                parseDeclaration();
            } else if (token.getType() == TokenType.IDENTIFIER) {
                parseAffectation();
            } else if (token.getType() == TokenType.KEYWORD_IF) {
                parseIf();
            } else if (token.getType() == TokenType.KEYWORD_BREAK) {
                addToTree("Break");
                advance();
                match(TokenType.DELIMITER_SEMICOLON);
            } else if (token.getType() == TokenType.KEYWORD_CONTINUE) {
                addToTree("Continue");
                advance();
                match(TokenType.DELIMITER_SEMICOLON);
            } else {
                addError("Instruction invalide dans le corps du do-while");
                advance();
            }
        }
        
        indentLevel--;
        match(TokenType.DELIMITER_RBRACE);
        
        addToTree("Condition While");
        indentLevel++;
        match(TokenType.KEYWORD_WHILE);
        match(TokenType.DELIMITER_LPAREN);
        parseCondition();
        match(TokenType.DELIMITER_RPAREN);
        match(TokenType.DELIMITER_SEMICOLON);
        indentLevel--;
        
        indentLevel--;
    }
    
    // If ::= if ( Condition ) { Instructions } [else { Instructions }]
    private void parseIf() {
        addToTree("Instruction If");
        indentLevel++;
        
        match(TokenType.KEYWORD_IF);
        match(TokenType.DELIMITER_LPAREN);
        parseCondition();
        match(TokenType.DELIMITER_RPAREN);
        match(TokenType.DELIMITER_LBRACE);
        
        addToTree("Corps du If");
        indentLevel++;
        
        while (currentToken() != null && 
               currentToken().getType() != TokenType.DELIMITER_RBRACE) {
            Token token = currentToken();
            
            if (token.getType() == TokenType.IDENTIFIER) {
                parseAffectation();
            } else if (token.getType() == TokenType.KEYWORD_VAR) {
                parseDeclaration();
            } else {
                advance();
            }
        }
        
        indentLevel--;
        match(TokenType.DELIMITER_RBRACE);
        
        // Partie else optionnelle
        if (currentToken() != null && currentToken().getType() == TokenType.KEYWORD_ELSE) {
            addToTree("Instruction Else");
            indentLevel++;
            advance();
            match(TokenType.DELIMITER_LBRACE);
            
            addToTree("Corps du Else");
            indentLevel++;
            
            while (currentToken() != null && 
                   currentToken().getType() != TokenType.DELIMITER_RBRACE) {
                Token token = currentToken();
                
                if (token.getType() == TokenType.IDENTIFIER) {
                    parseAffectation();
                } else if (token.getType() == TokenType.KEYWORD_VAR) {
                    parseDeclaration();
                } else {
                    advance();
                }
            }
            
            indentLevel--;
            match(TokenType.DELIMITER_RBRACE);
            indentLevel--;
        }
        
        indentLevel--;
    }
    
    // Condition ::= Expression OperateurComparaison Expression
    private void parseCondition() {
        parseExpression();
        
        Token token = currentToken();
        if (token != null && isComparisonOperator(token.getType())) {
            addToTree("Opérateur de comparaison: " + token.getValue());
            advance();
            parseExpression();
        }
    }
    
    // Expression ::= Terme ((+|-) Terme)*
    private void parseExpression() {
        parseTerm();
        
        while (currentToken() != null && 
               (currentToken().getType() == TokenType.OP_PLUS || 
                currentToken().getType() == TokenType.OP_MINUS)) {
            addToTree("Opérateur: " + currentToken().getValue());
            advance();
            parseTerm();
        }
    }
    
    // Terme ::= Facteur ((*|/) Facteur)*
    private void parseTerm() {
        parseFactor();
        
        while (currentToken() != null && 
               (currentToken().getType() == TokenType.OP_MULTIPLY || 
                currentToken().getType() == TokenType.OP_DIVIDE)) {
            addToTree("Opérateur: " + currentToken().getValue());
            advance();
            parseFactor();
        }
    }
    
    // Facteur ::= NUMBER | IDENTIFIER | ( Expression )
    private void parseFactor() {
        Token token = currentToken();
        
        if (token == null) {
            addError("Expression attendue");
            return;
        }
        
        if (token.getType() == TokenType.NUMBER) {
            addToTree("Nombre: " + token.getValue());
            advance();
        } else if (token.getType() == TokenType.IDENTIFIER) {
            addToTree("Identifiant: " + token.getValue());
            advance();
            
            // Gestion post-incrémentation/décrémentation
            if (currentToken() != null && 
                (currentToken().getType() == TokenType.OP_INCREMENT || 
                 currentToken().getType() == TokenType.OP_DECREMENT)) {
                addToTree("Post-opérateur: " + currentToken().getValue());
                advance();
            }
        } else if (token.getType() == TokenType.DELIMITER_LPAREN) {
            advance();
            parseExpression();
            match(TokenType.DELIMITER_RPAREN);
        } else {
            addError("Facteur invalide: " + token.getValue());
            advance();
        }
    }
    
    private boolean isComparisonOperator(TokenType type) {
        return type == TokenType.OP_EQUAL ||
               type == TokenType.OP_NOT_EQUAL ||
               type == TokenType.OP_LESS ||
               type == TokenType.OP_GREATER ||
               type == TokenType.OP_LESS_EQUAL ||
               type == TokenType.OP_GREATER_EQUAL;
    }
    
    private Token currentToken() {
        if (position < tokens.size()) {
            return tokens.get(position);
        }
        return null;
    }
    
    private void advance() {
        position++;
    }
    
    private void match(TokenType expectedType) {
        Token token = currentToken();
        
        if (token == null) {
            addError("Fin inattendue du programme, attendu: " + expectedType);
            return;
        }
        
        if (token.getType() != expectedType) {
            addError("Attendu " + expectedType + ", trouvé " + token.getValue() + 
                    " (ligne " + token.getLine() + ")");
        }
        
        advance();
    }
    
    private void addToTree(String node) {
        for (int i = 0; i < indentLevel; i++) {
            parseTree.append("  ");
        }
        parseTree.append(node).append("\n");
    }
    
    private void addError(String message) {
        Token token = currentToken();
        if (token != null) {
            errors.add(new CompilationError(
                CompilationError.ErrorType.SYNTAX,
                message,
                token.getLine(),
                token.getColumn()
            ));
        } else {
            errors.add(new CompilationError(
                CompilationError.ErrorType.SYNTAX,
                message,
                0,
                0
            ));
        }
    }
}
