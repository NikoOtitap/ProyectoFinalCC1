/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.parser;

import java.util.LinkedHashMap;

/**
 *
 * @author oliva
 */
public record CrearTabla(String tabla, LinkedHashMap<String, String> columnas) implements Instruccion {
}
