/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.parser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 *
 * @author oliva
 */
public class Parser {

    private static final List<String> TIPOS = List.of("INT", "TEXT", "REAL", "BOOLEAN");

    private static final List<String> PALABRAS_CLAVE = List.of(
            "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
            "DELETE", "CREATE", "DROP", "TABLE", "BETWEEN", "AND", "PRIMARY");

    private final Tokenizador tokenizador = new Tokenizador();
    private List<String> tokens;
    private int i;

    public Instruccion analizar(String texto) {
        tokens = tokenizador.tokenizar(texto);
        i = 0;

        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("Comando vacio");
        }

        String palabra = siguiente().toUpperCase();
        Instruccion instruccion = switch (palabra) {
            case "CREATE" ->
                crearTabla();
            case "DROP" ->
                eliminarTabla();
            case "INSERT" ->
                insertar();
            case "SELECT" ->
                seleccionar();
            case "UPDATE" ->
                actualizar();
            case "DELETE" ->
                eliminar();
            case "SHOW" ->
                mostrarTablas();
            case "EXIT" ->
                new Salir();
            default ->
                throw new IllegalArgumentException("Comando desconocido: " + palabra);
        };

        if (hayMas() && actual().equals(";")) {
            i++;
        }
        if (hayMas()) {
            throw new IllegalArgumentException("Sobra texto despues del comando: " + actual());
        }
        return instruccion;
    }

    private Instruccion crearTabla() {
        esperar("TABLE");
        String tabla = identificador();
        esperar("(");

        LinkedHashMap<String, String> columnas = new LinkedHashMap<>();
        boolean clavePrimariaDeclarada = false;
        do {
            String nombre = identificador();
            String tipo = siguiente().toUpperCase();
            if (!TIPOS.contains(tipo)) {
                throw new IllegalArgumentException("Tipo no valido: " + tipo + " (use INT, TEXT, REAL o BOOLEAN)");
            }
            if (columnas.containsKey(nombre)) {
                throw new IllegalArgumentException("Columna repetida: " + nombre);
            }
            if (esPalabra("PRIMARY")) {
                if (!columnas.isEmpty()) {
                    throw new IllegalArgumentException("La clave primaria debe ser la primera columna");
                }
                i++;
                esperar("KEY");
                clavePrimariaDeclarada = true;
            }
            columnas.put(nombre, tipo);
        } while (coma());

        if (!clavePrimariaDeclarada) {
            throw new IllegalArgumentException("La primera columna debe declararse como PRIMARY KEY");
        }

        esperar(")");
        return new CrearTabla(tabla, columnas);
    }

    private Instruccion eliminarTabla() {
        esperar("TABLE");
        return new EliminarTabla(identificador());
    }

    private Instruccion insertar() {
        esperar("INTO");
        String tabla = identificador();
        esperar("VALUES");
        esperar("(");

        List<Object> valores = new ArrayList<>();
        do {
            valores.add(valor());
        } while (coma());

        esperar(")");
        return new Insertar(tabla, valores);
    }

    private Instruccion seleccionar() {
        List<String> columnas = new ArrayList<>();
        if (hayMas() && actual().equals("*")) {
            i++;
        } else {
            do {
                columnas.add(identificador());
            } while (coma());
        }
        esperar("FROM");
        String tabla = identificador();
        return new Seleccionar(tabla, columnas, condicionOpcional());
    }

    private Instruccion actualizar() {
        String tabla = identificador();
        esperar("SET");
        String columna = identificador();
        esperar("=");
        Object nuevoValor = valor();
        return new Actualizar(tabla, columna, nuevoValor, condicionOpcional());
    }

    private Instruccion eliminar() {
        esperar("FROM");
        String tabla = identificador();
        return new Eliminar(tabla, condicionOpcional());
    }

    private Instruccion mostrarTablas() {
        esperar("TABLES");
        return new MostrarTablas();
    }

    private Condicion condicionOpcional() {
        if (!esPalabra("WHERE")) {
            return null;
        }
        i++;

        String columna = identificador();
        String simbolo = siguiente();

        if (simbolo.equalsIgnoreCase("BETWEEN")) {
            Object desde = valor();
            esperar("AND");
            Object hasta = valor();
            return new Condicion(columna, Condicion.Operador.ENTRE, List.of(desde, hasta));
        }

        Condicion.Operador operador = switch (simbolo) {
            case "=" ->
                Condicion.Operador.IGUAL;
            case "<" ->
                Condicion.Operador.MENOR;
            case ">" ->
                Condicion.Operador.MAYOR;
            case "<=" ->
                Condicion.Operador.MENOR_IGUAL;
            case ">=" ->
                Condicion.Operador.MAYOR_IGUAL;
            default ->
                throw new IllegalArgumentException("Operador no valido: " + simbolo);
        };
        return new Condicion(columna, operador, List.of(valor()));
    }

    private Object valor() {
        String token = siguiente();

        if (token.startsWith("'")) {
            return token.substring(1, token.length() - 1);
        }
        if (token.equalsIgnoreCase("true")) {
            return true;
        }
        if (token.equalsIgnoreCase("false")) {
            return false;
        }
        if (Character.isDigit(token.charAt(0)) || token.charAt(0) == '-') {
            try {
                if (token.contains(".")) {
                    return Double.valueOf(token);
                }
                return Integer.valueOf(token);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Numero fuera de rango: " + token);
            }
        }
        throw new IllegalArgumentException("Se esperaba un valor y se encontro '" + token + "'");
    }

    private boolean hayMas() {
        return i < tokens.size();
    }

    private String actual() {
        return tokens.get(i);
    }

    private String siguiente() {
        if (!hayMas()) {
            throw new IllegalArgumentException("El comando esta incompleto");
        }
        return tokens.get(i++);
    }

    private boolean esPalabra(String palabra) {
        return hayMas() && actual().equalsIgnoreCase(palabra);
    }

    private boolean coma() {
        if (hayMas() && actual().equals(",")) {
            i++;
            return true;
        }
        return false;
    }

    private void esperar(String esperado) {
        String token = siguiente();
        if (!token.equalsIgnoreCase(esperado)) {
            throw new IllegalArgumentException("Se esperaba '" + esperado + "' y se encontro '" + token + "'");
        }
    }

    private String identificador() {
        String token = siguiente();
        if (!(Character.isLetter(token.charAt(0)) || token.charAt(0) == '_') || PALABRAS_CLAVE.contains(token.toUpperCase())) {
            throw new IllegalArgumentException("Se esperaba un nombre y se encontro '" + token + "'");
        }
        return token;
    }
}