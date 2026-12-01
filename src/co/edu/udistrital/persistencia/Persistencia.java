/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author USER
 */
package motorbasededatospfcienciasi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Persistencia {

    private final Path directorio;

    public Persistencia(Path directorio) throws IOException {
        this.directorio = directorio;
        Files.createDirectories(directorio);
    }

    // ---------- guardar ----------
    public void guardar(Tabla tabla) throws IOException {
        String nombre = tabla.getNombreTabla();

        List<String> esquema = new ArrayList<>();
        for (var campo : tabla.getCampos().entrySet()) {
            esquema.add(campo.getKey() + "\t" + campo.getValue());
        }

        List<String> datos = new ArrayList<>();
        for (Elemento e : tabla.inorder()) {
            StringBuilder linea = new StringBuilder().append(e.getClave());
            for (String campo : tabla.getCampos().keySet()) {
                linea.append('\t').append(escapar(e.getValor(campo)));
            }
            datos.add(linea.toString());
        }

        escribirAtomico(archivo(nombre, ".schema"), esquema);
        escribirAtomico(archivo(nombre, ".data"), datos);
    }

    // ---------- cargar ----------
    public Tabla cargar(String nombre) throws IOException {
        Path rutaEsquema = archivo(nombre, ".schema");
        if (!Files.exists(rutaEsquema)) {
            throw new NoSuchFileException("No existe la tabla: " + nombre);
        }

        LinkedHashMap<String, String> campos = new LinkedHashMap<>();
        for (String linea : Files.readAllLines(rutaEsquema, StandardCharsets.UTF_8)) {
            if (linea.isBlank()) continue;
            String[] p = linea.split("\t");
            if (p.length != 2) throw new IOException("Esquema corrupto: " + linea);
            campos.put(p[0], p[1]);
        }

        List<Elemento> elementos = new ArrayList<>();
        Path rutaDatos = archivo(nombre, ".data");

        if (Files.exists(rutaDatos)) {
            int numero = 0;
            for (String linea : Files.readAllLines(rutaDatos, StandardCharsets.UTF_8)) {
                numero++;
                if (linea.isBlank()) continue;

                String[] p = linea.split("\t", -1);
                if (p.length != campos.size() + 1) {
                    throw new IOException("Línea " + numero + " corrupta en " + nombre);
                }
                try {
                    Elemento e = new Elemento(Integer.parseInt(p[0]));
                    int i = 1;
                    for (var campo : campos.entrySet()) {
                        String texto = desescapar(p[i++]);
                        if (texto != null) {
                            e.setValor(campo.getKey(), convertir(campo.getValue(), texto));
                        }
                    }
                    elementos.add(e);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Línea " + numero + " inválida: " + ex.getMessage(), ex);
                }
            }
        }

        Tabla tabla = new Tabla(nombre, campos);
        try {
            tabla.cargar(elementos);           // valida y reconstruye el AVL
        } catch (IllegalArgumentException ex) {
            throw new IOException("Datos inconsistentes: " + ex.getMessage(), ex);
        }
        return tabla;
    }

    public Map<String, Tabla> cargarTodas() throws IOException {
        Map<String, Tabla> tablas = new LinkedHashMap<>();
        try (var stream = Files.list(directorio)) {
            for (Path p : stream.sorted().toList()) {
                String archivo = p.getFileName().toString();
                if (archivo.endsWith(".schema")) {
                    String nombre = archivo.substring(0, archivo.length() - ".schema".length());
                    tablas.put(nombre, cargar(nombre));
                }
            }
        }
        return tablas;
    }

    public void eliminar(String nombre) throws IOException {   
        Files.deleteIfExists(archivo(nombre, ".data"));
        Files.deleteIfExists(archivo(nombre, ".schema"));
    }

    private Path archivo(String nombre, String extension) {
        if (!nombre.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Nombre de tabla inválido: " + nombre);
        }
        return directorio.resolve(nombre + extension);
    }

    private void escribirAtomico(Path destino, List<String> lineas) throws IOException {
        Path temporal = Path.of(destino + ".tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, destino,
                StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private Object convertir(String tipo, String texto) {
        return switch (tipo.toUpperCase()) {
            case "INT"     -> Integer.parseInt(texto);
            case "REAL"    -> Double.parseDouble(texto);
            case "BOOLEAN" -> Boolean.parseBoolean(texto);
            case "TEXT"    -> texto;
            default -> throw new IllegalArgumentException("Tipo desconocido: " + tipo);
        };
    }

    private String escapar(Object valor) {
        if (valor == null) return "\\N";
        return valor.toString()
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String desescapar(String s) {
        if (s.equals("\\N")) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char sig = s.charAt(++i);
                switch (sig) {
                    case 't' -> sb.append('\t');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    default  -> sb.append(sig);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
