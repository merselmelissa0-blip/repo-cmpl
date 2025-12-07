/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.compilation;

public class CompilationError {
    private ErrorType type;
    private String message;
    private int line;
    private int column;
    
    public CompilationError(ErrorType type, String message, int line, int column) {
        this.type = type;
        this.message = message;
        this.line = line;
        this.column = column;
    }
    
    public ErrorType getType() {
        return type;
    }
    
    public String getMessage() {
        return message;
    }
    
    public int getLine() {
        return line;
    }
    
    public int getColumn() {
        return column;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] Ligne %d, Colonne %d : %s", 
                           type, line, column, message);
    }
    
    public enum ErrorType {
        LEXICAL,
        SYNTAX
    }
}