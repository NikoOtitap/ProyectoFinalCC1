/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.parser;

import java.util.List;

/**
 *
 * @author oliva
 */
public record Condicion(String columna, Operador operador, List<Object> valores) {

    public enum Operador {
        IGUAL, MENOR, MAYOR, MENOR_IGUAL, MAYOR_IGUAL, ENTRE
    }
}
