/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.compilation;

public enum TokenType {
    // Mots-clés JavaScript
    KEYWORD_VAR,
    KEYWORD_IF,
    KEYWORD_ELSE,
    KEYWORD_DO,
    KEYWORD_WHILE,
    KEYWORD_FOR,
    KEYWORD_SWITCH,
    KEYWORD_CASE,
    KEYWORD_BREAK,
    KEYWORD_CONTINUE,
    KEYWORD_FUNCTION,
    KEYWORD_RETURN,
    
    // Mots-clés personnalisés
    KEYWORD_MERSEL,
    KEYWORD_MELISSA,
    
    // Identificateurs et littéraux
    IDENTIFIER,
    NUMBER,
    
    // Opérateurs arithmétiques
    OP_PLUS,           // +
    OP_MINUS,          // -
    OP_MULTIPLY,       // *
    OP_DIVIDE,         // /
    
    // Opérateurs d'affectation
    OP_ASSIGN,         // =
    
    // Opérateurs de comparaison
    OP_EQUAL,          // ==
    OP_NOT_EQUAL,      // !=
    OP_LESS,           // <
    OP_GREATER,        // >
    OP_LESS_EQUAL,     // <=
    OP_GREATER_EQUAL,  // >=
    
    // Opérateurs logiques
    OP_AND,            // &&
    OP_OR,             // ||
    OP_NOT,            // !
    
    // Opérateurs d'incrémentation/décrémentation
    OP_INCREMENT,      // ++
    OP_DECREMENT,      // --
    
    // Délimiteurs
    DELIMITER_LPAREN,      // (
    DELIMITER_RPAREN,      // )
    DELIMITER_LBRACE,      // {
    DELIMITER_RBRACE,      // }
    DELIMITER_SEMICOLON,   // ;
    DELIMITER_COMMA,       // ,
    
    // Fin de fichier
    EOF
}
