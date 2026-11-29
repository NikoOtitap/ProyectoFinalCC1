/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.parser;

/**
 *
 * @author oliva
 */
public record Actualizar(String tabla, String columna, Object nuevoValor, Condicion condicion) implements Instruccion {
}
