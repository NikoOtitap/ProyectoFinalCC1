/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.parser;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author oliva
 */
public class Tokenizador {

    public List<String> tokenizar(String texto) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        int largo = texto.length();

        while (i < largo) {
            char caracter = texto.charAt(i);

            if (Character.isWhitespace(caracter)) {
                i++;

            } 
            else if (caracter == '\'') {
                StringBuilder literal = new StringBuilder("'");
                i++;
                boolean cerrado = false;
                while (i < largo) {
                    char actual = texto.charAt(i);
                    if (actual == '\'') {
                        if (i + 1 < largo && texto.charAt(i + 1) == '\'') {
                            literal.append('\'');
                            i += 2;
                        } 
                        else {
                            literal.append('\'');
                            i++;
                            cerrado = true;
                            break;
                        }
                    } 
                    else {
                        literal.append(actual);
                        i++;
                    }
                }
                if (!cerrado) {
                    throw new IllegalArgumentException("Texto sin cerrar: falta la comilla final");
                }
                tokens.add(literal.toString());

            } 
            else if (Character.isDigit(caracter) || (caracter == '-' && i + 1 < largo && Character.isDigit(texto.charAt(i + 1)))) {
                int inicio = i;
                i++;
                boolean hayPunto = false;
                while (i < largo) {
                    char actual = texto.charAt(i);
                    if (Character.isDigit(actual)) {
                        i++;
                    } 
                    else if (actual == '.' && !hayPunto && i + 1 < largo && Character.isDigit(texto.charAt(i + 1))) {
                        hayPunto = true;
                        i++;
                    }
                    else {
                        break;
                    }
                }
                tokens.add(texto.substring(inicio, i));

            } 
            else if (Character.isLetter(caracter) || caracter == '_') {
                int inicio = i;
                while (i < largo && (Character.isLetterOrDigit(texto.charAt(i)) || texto.charAt(i) == '_')) {
                    i++;
                }
                tokens.add(texto.substring(inicio, i));

            } 
            else if (caracter == '<' || caracter == '>') {
                if (i + 1 < largo && texto.charAt(i + 1) == '=') {
                    tokens.add(caracter + "=");
                    i += 2;
                } 
                else {
                    tokens.add(String.valueOf(caracter));
                    i++;
                }

            } 
            else if (caracter == '(' || caracter == ')' || caracter == ',' || caracter == '*' || caracter == '=' || caracter == ';') {
                tokens.add(String.valueOf(caracter));
                i++;

            } 
            else {
                throw new IllegalArgumentException("Caracter no valido: '" + caracter + "'");
            }
        }

        return tokens;
    }
}
