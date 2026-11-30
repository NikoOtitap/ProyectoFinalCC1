package co.edu.udistrital.motor;

import java.util.LinkedHashMap;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
public record Resultado(
    boolean exitoso,
    String mensaje,
    List<String> columnas,
    List<LinkedHashMap<String, Object>> filas
) {
}