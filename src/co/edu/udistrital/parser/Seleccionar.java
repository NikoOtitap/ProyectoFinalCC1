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
public record Seleccionar(String tabla, List<String> columnas, Condicion condicion) implements Instruccion {
}
