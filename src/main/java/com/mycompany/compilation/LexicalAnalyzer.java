/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.compilation;

import java.util.ArrayList;
import java.util.List;

public class LexicalAnalyzer {
    private String sourceCode;
    private int position;
    private int line;
    private int column;
    private List<Token> tokens;
    private List<CompilationError> errors;
    
    public LexicalAnalyzer(String sourceCode) {
        this.sourceCode = sourceCode;
        this.position = 0;
        this.line = 1;
        this.column = 1;
        this.tokens = new ArrayList<>();
        this.errors = new ArrayList<>();
    }
    
    public List<Token> getTokens() {
        return tokens;
    }
    
    public List<CompilationError> getErrors() {
        return errors;
    }
    
    public void analyze() {
        while (position < sourceCode.length()) {
            char currentChar = sourceCode.charAt(position);
            
            // Ignorer les espaces et tabulations
            if (currentChar == ' ' || currentChar == '\t') {
                advance();
                continue;
            }
            
            // Ignorer les sauts de ligne
            if (currentChar == '\n') {
                line++;
                column = 1;
                position++;
                continue;
            }
            
            // Ignorer les retours chariot
            if (currentChar == '\r') {
                advance();
                continue;
            }
            
            // Commentaires
            if (currentChar == '/' && peek() == '/') {
                skipComment();
                continue;
            }
            
            // Nombres
            if (isDigit(currentChar)) {
                scanNumber();
                continue;
            }
            
            // Identifiants et mots-clés
            if (isAlpha(currentChar)) {
                scanIdentifier();
                continue;
            }
            
            // Opérateurs et délimiteurs
            if (scanOperatorOrDelimiter()) {
                continue;
            }
            
            // Caractère invalide
            addError("Caractère invalide : '" + currentChar + "'");
            advance();
        }
    }
    
    private void scanNumber() {
        int startLine = line;
        int startColumn = column;
        StringBuilder number = new StringBuilder();
        
        while (position < sourceCode.length() && isDigit(sourceCode.charAt(position))) {
            number.append(sourceCode.charAt(position));
            advance();
        }
        
        tokens.add(new Token(TokenType.NUMBER, number.toString(), startLine, startColumn));
    }
    
    private void scanIdentifier() {
        int startLine = line;
        int startColumn = column;
        StringBuilder identifier = new StringBuilder();
        
        while (position < sourceCode.length() && 
               (isAlpha(sourceCode.charAt(position)) || 
                isDigit(sourceCode.charAt(position)) || 
                sourceCode.charAt(position) == '_')) {
            identifier.append(sourceCode.charAt(position));
            advance();
        }
        
        String value = identifier.toString();
        TokenType type = getKeywordType(value);
        
        if (type != null) {
            tokens.add(new Token(type, value, startLine, startColumn));
        } else {
            tokens.add(new Token(TokenType.IDENTIFIER, value, startLine, startColumn));
        }
    }
    
    private boolean scanOperatorOrDelimiter() {
        int startLine = line;
        int startColumn = column;
        char currentChar = sourceCode.charAt(position);
        
        // Opérateurs à deux caractères
        if (position + 1 < sourceCode.length()) {
            String twoChar = "" + currentChar + sourceCode.charAt(position + 1);
            TokenType type = getTwoCharOperatorType(twoChar);
            
            if (type != null) {
                tokens.add(new Token(type, twoChar, startLine, startColumn));
                position += 2;
                column += 2;
                return true;
            }
        }
        
        // Opérateurs et délimiteurs à un caractère
        TokenType type = getSingleCharType(currentChar);
        if (type != null) {
            tokens.add(new Token(type, "" + currentChar, startLine, startColumn));
            advance();
            return true;
        }
        
        return false;
    }
    
    private TokenType getKeywordType(String keyword) {
        switch (keyword) {
            case "var": return TokenType.KEYWORD_VAR;
            case "if": return TokenType.KEYWORD_IF;
            case "else": return TokenType.KEYWORD_ELSE;
            case "do": return TokenType.KEYWORD_DO;
            case "while": return TokenType.KEYWORD_WHILE;
            case "for": return TokenType.KEYWORD_FOR;
            case "switch": return TokenType.KEYWORD_SWITCH;
            case "case": return TokenType.KEYWORD_CASE;
            case "break": return TokenType.KEYWORD_BREAK;
            case "continue": return TokenType.KEYWORD_CONTINUE;
            case "function": return TokenType.KEYWORD_FUNCTION;
            case "return": return TokenType.KEYWORD_RETURN;
            case "mersel": return TokenType.KEYWORD_MERSEL;
            case "melissa": return TokenType.KEYWORD_MELISSA;
            default: return null;
        }
    }
    
    private TokenType getTwoCharOperatorType(String op) {
        switch (op) {
            case "==": return TokenType.OP_EQUAL;
            case "!=": return TokenType.OP_NOT_EQUAL;
            case "<=": return TokenType.OP_LESS_EQUAL;
            case ">=": return TokenType.OP_GREATER_EQUAL;
            case "&&": return TokenType.OP_AND;
            case "||": return TokenType.OP_OR;
            case "++": return TokenType.OP_INCREMENT;
            case "--": return TokenType.OP_DECREMENT;
            default: return null;
        }
    }
    
    private TokenType getSingleCharType(char c) {
        switch (c) {
            case '+': return TokenType.OP_PLUS;
            case '-': return TokenType.OP_MINUS;
            case '*': return TokenType.OP_MULTIPLY;
            case '/': return TokenType.OP_DIVIDE;
            case '=': return TokenType.OP_ASSIGN;
            case '<': return TokenType.OP_LESS;
            case '>': return TokenType.OP_GREATER;
            case '!': return TokenType.OP_NOT;
            case '(': return TokenType.DELIMITER_LPAREN;
            case ')': return TokenType.DELIMITER_RPAREN;
            case '{': return TokenType.DELIMITER_LBRACE;
            case '}': return TokenType.DELIMITER_RBRACE;
            case ';': return TokenType.DELIMITER_SEMICOLON;
            case ',': return TokenType.DELIMITER_COMMA;
            default: return null;
        }
    }
    
    private void skipComment() {
        while (position < sourceCode.length() && sourceCode.charAt(position) != '\n') {
            advance();
        }
    }
    
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
    
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }
    
    private char peek() {
        if (position + 1 < sourceCode.length()) {
            return sourceCode.charAt(position + 1);
        }
        return '\0';
    }
    
    private void advance() {
        position++;
        column++;
    }
    
    private void addError(String message) {
        addError(message, line, column);
    }
    
    private void addError(String message, int errorLine, int errorColumn) {
        errors.add(new CompilationError(
            CompilationError.ErrorType.LEXICAL,
            message,
            errorLine,
            errorColumn
        ));
    }
}