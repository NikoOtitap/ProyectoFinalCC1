/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.motor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import co.edu.udistrital.parser.Actualizar;
import co.edu.udistrital.parser.Condicion;
import co.edu.udistrital.parser.CrearTabla;
import co.edu.udistrital.parser.Eliminar;
import co.edu.udistrital.parser.EliminarTabla;
import co.edu.udistrital.parser.Insertar;
import co.edu.udistrital.parser.Instruccion;
import co.edu.udistrital.parser.MostrarTablas;
import co.edu.udistrital.parser.Parser;
import co.edu.udistrital.parser.Salir;
import co.edu.udistrital.parser.Seleccionar;
import co.edu.udistrital.persistencia.Persistencia;
import co.edu.udistrital.tablas.Elemento;
import co.edu.udistrital.tablas.Tabla;

/**
 *
 * @author USER
 */
public class Motor {

    private final Parser parser;
    private final LinkedHashMap<String, Tabla> tablas;
    private final Persistencia persistencia;                       

    public Motor(Persistencia persistencia) throws IOException {  
        this.parser = new Parser();
        this.persistencia = persistencia;
        this.tablas = new LinkedHashMap<>(persistencia.cargarTodas()); 
    }

    public Resultado ejecutar(String comando) {
        if (comando == null) {
            return resultadoError("El comando no puede ser null.");
        }
        try {
            Instruccion instruccion = parser.analizar(comando);
            return procesar(instruccion);
        } catch (IllegalArgumentException e) {
            return resultadoError(e.getMessage());
        } catch (IOException e) {                                   
            return resultadoError("Error de almacenamiento: " + e.getMessage());
        }
    }

    private Resultado procesar(Instruccion instruccion) throws IOException {
        if (instruccion instanceof CrearTabla crearTabla) {
            return crearTabla(crearTabla);
        }
        if (instruccion instanceof EliminarTabla eliminarTabla) {
            return eliminarTabla(eliminarTabla);
        }
        if (instruccion instanceof Insertar insertar) {
            return insertar(insertar);
        }
        if (instruccion instanceof Seleccionar seleccionar) {
            return seleccionar(seleccionar);
        }
        if (instruccion instanceof Actualizar actualizar) {
            return actualizar(actualizar);
        }
        if (instruccion instanceof Eliminar eliminar) {
            return eliminar(eliminar);
        }
        if (instruccion instanceof MostrarTablas) {
            return mostrarTablas();
        }
        if (instruccion instanceof Salir) {
            return resultadoOperacion("Se recibió la instrucción EXIT.");
        }

        return resultadoError("Tipo de instrucción no reconocido por el motor.");
    }

    private Resultado crearTabla(CrearTabla instruccion) throws IOException {
        String nombre = instruccion.tabla();
        LinkedHashMap<String, String> campos = instruccion.columnas();

        if (tablas.containsKey(nombre)) {
            throw new IllegalArgumentException("La tabla ya existe: " + nombre);
        }
        if (campos.isEmpty()) {
            throw new IllegalArgumentException("La tabla debe tener al menos una columna.");
        }

        String columnaClave = obtenerColumnaClave(campos);
        if (!"INT".equalsIgnoreCase(campos.get(columnaClave))) {
            throw new IllegalArgumentException("La primera columna (clave primaria) debe ser de tipo INT: " + columnaClave);
        }

        Tabla tabla = new Tabla(nombre, new LinkedHashMap<>(campos));
        try {
            persistencia.guardar(tabla);
        } catch (IOException e) {
            persistencia.eliminar(nombre);       
            throw e;
        }
        tablas.put(nombre, tabla);             

        return resultadoOperacion("Tabla creada correctamente: " + nombre);
    }

    private Resultado eliminarTabla(EliminarTabla instruccion) throws IOException {
        String nombre = instruccion.tabla();

        if (!tablas.containsKey(nombre)) {
            throw new IllegalArgumentException("La tabla no existe: " + nombre);
        }
        persistencia.eliminar(nombre);           // primero el disco
        tablas.remove(nombre);                   // luego la memoria

        return resultadoOperacion("Tabla eliminada correctamente: " + nombre);
    }

    private Resultado insertar(Insertar instruccion) throws IOException {
        Tabla tabla = obtenerTabla(instruccion.tabla());
        LinkedHashMap<String, String> campos = (LinkedHashMap<String, String>) tabla.getCampos();
        List<String> columnas = obtenerNombresColumnas(campos);
        List<Object> valores = instruccion.valores();

        if (valores.size() != columnas.size()) {
            throw new IllegalArgumentException("Cantidad de valores incorrecta: se esperaban " + columnas.size() + " y se recibieron " + valores.size());
        }

        Object valorClave = valores.get(0);
        if (!(valorClave instanceof Integer)) {
            throw new IllegalArgumentException("El valor de la primera columna (" + columnas.get(0) + ") debe ser INT.");
        }

        int clave = (Integer) valorClave;
        LinkedHashMap<String, Object> datos = new LinkedHashMap<>();

        for (int indiceValor = 1; indiceValor < columnas.size(); indiceValor++) {
            datos.put(columnas.get(indiceValor), valores.get(indiceValor));
        }

        tabla.insertar(clave, datos);
        guardar(tabla);

        return resultadoOperacion("Registro insertado correctamente en " + instruccion.tabla());
    }

    private Resultado seleccionar(Seleccionar instruccion) {
        Tabla tabla = obtenerTabla(instruccion.tabla());
        LinkedHashMap<String, String> campos = (LinkedHashMap<String, String>) tabla.getCampos();
        List<String> columnas = instruccion.columnas().isEmpty() ? obtenerNombresColumnas(campos) : new ArrayList<>(instruccion.columnas());

        validarColumnasSeleccionadas(campos, columnas);

        List<Elemento> elementos = instruccion.condicion() == null ? tabla.getArbol().inorder() : buscarElementos(tabla, instruccion.condicion());

        String columnaClave = obtenerColumnaClave(campos);
        List<LinkedHashMap<String, Object>> filas = new ArrayList<>();

        for (Elemento elemento : elementos) {
            LinkedHashMap<String, Object> fila = new LinkedHashMap<>();

            for (String columna : columnas) {
                Object valor = columna.equals(columnaClave) ? elemento.getClave() : elemento.getValor(columna);
                fila.put(columna, valor);
            }

            filas.add(fila);
        }

        return resultadoConsulta("Consulta realizada correctamente. Registros encontrados: " + filas.size(),columnas,filas);
    }

    private Resultado actualizar(Actualizar instruccion) throws IOException {
        Tabla tabla = obtenerTabla(instruccion.tabla());

        if (instruccion.condicion() == null) {
            throw new IllegalArgumentException("UPDATE requiere una condición WHERE.");
        }

        List<Elemento> elementos = buscarElementos(tabla, instruccion.condicion());
        tabla.update(elementos, instruccion.columna(), instruccion.nuevoValor());
        
        guardar(tabla);

        return resultadoOperacion("Registros actualizados: " + elementos.size());
    }

    private Resultado eliminar(Eliminar instruccion) throws IOException {
        Tabla tabla = obtenerTabla(instruccion.tabla());

        if (instruccion.condicion() == null) {
            throw new IllegalArgumentException("DELETE requiere una condición WHERE.");
        }

        List<Elemento> elementos = buscarElementos(tabla, instruccion.condicion());

        for (Elemento elemento : elementos) {
            tabla.eliminarElemento(elemento.getClave());
        }
        if (!elementos.isEmpty()) {
            guardar(tabla);                      
        }

        return resultadoOperacion("Registros eliminados: " + elementos.size());
    }

    private Resultado mostrarTablas() {
        List<String> columnas = List.of("tabla");
        List<LinkedHashMap<String, Object>> filas = new ArrayList<>();

        for (var entrada : tablas.entrySet()) {
            LinkedHashMap<String, Object> fila = new LinkedHashMap<>();
            fila.put("tabla", entrada.getKey());
            filas.add(fila);
        }

        String mensaje = filas.isEmpty() ? "No hay tablas creadas." : "Tablas encontradas: " + filas.size();

        return resultadoConsulta(mensaje, columnas, filas);
    }

    private List<Elemento> buscarElementos(Tabla tabla, Condicion condicion) {
        validarCondicion(tabla, condicion);

        String columnaClave = obtenerColumnaClave((LinkedHashMap<String, String>) tabla.getCampos());
        if (condicion.columna().equals(columnaClave)) {
            return buscarElementosPorClave(tabla, condicion);
        }

        List<Elemento> elementosEncontrados = new ArrayList<>();
        String tipo = tabla.getCampos().get(condicion.columna());

        for (Elemento elemento : tabla.getArbol().inorder()) {
            if (cumpleCondicion(elemento.getValor(condicion.columna()), tipo, condicion)) {
                elementosEncontrados.add(elemento);
            }
        }

        return elementosEncontrados;
    }

    private List<Elemento> buscarElementosPorClave(Tabla tabla, Condicion condicion) {
        List<Elemento> elementosEncontrados = new ArrayList<>();
        List<Object> valores = condicion.valores();

        switch (condicion.operador()) {
            case IGUAL -> {
                Elemento elemento = tabla.buscarElemento((Integer) valores.get(0));
                if (elemento != null) {
                    elementosEncontrados.add(elemento);
                }
            }
            case MENOR -> elementosEncontrados.addAll(
                    tabla.getArbol().buscarRango(null, false, (Integer) valores.get(0), false));
            case MENOR_IGUAL -> elementosEncontrados.addAll(
                    tabla.getArbol().buscarRango(null, false, (Integer) valores.get(0), true));
            case MAYOR -> elementosEncontrados.addAll(
                    tabla.getArbol().buscarRango((Integer) valores.get(0), false, null, false));
            case MAYOR_IGUAL -> elementosEncontrados.addAll(
                    tabla.getArbol().buscarRango((Integer) valores.get(0), true, null, false));
            case ENTRE -> elementosEncontrados.addAll(
                    tabla.getArbol().buscarRango((Integer) valores.get(0), true,(Integer) valores.get(1), true));
        }

        return elementosEncontrados;
    }

    private boolean cumpleCondicion(Object valorRegistro, String tipo, Condicion condicion) {
        List<Object> valores = condicion.valores();

        if (condicion.operador() == Condicion.Operador.IGUAL) {
            return valorRegistro.equals(valores.get(0));
        }

        if (condicion.operador() == Condicion.Operador.ENTRE) {
            return compararNumeros(valorRegistro, valores.get(0), tipo) >= 0 && compararNumeros(valorRegistro, valores.get(1), tipo) <= 0;
        }

        int comparacion = compararNumeros(valorRegistro, valores.get(0), tipo);

        return switch (condicion.operador()) {
            case MENOR -> comparacion < 0;
            case MAYOR -> comparacion > 0;
            case MENOR_IGUAL -> comparacion <= 0;
            case MAYOR_IGUAL -> comparacion >= 0;
            case IGUAL, ENTRE -> false;
        };
    }

    private int compararNumeros(Object valorRegistro, Object valorCondicion, String tipo) {
        if ("INT".equalsIgnoreCase(tipo)) {
            int registro = (Integer) valorRegistro;
            int condicion = (Integer) valorCondicion;

            if (registro < condicion) {
                return -1;
            }
            if (registro > condicion) {
                return 1;
            }
            return 0;
        }

        double registro = (Double) valorRegistro;
        double condicion = (Double) valorCondicion;

        if (registro < condicion) {
            return -1;
        }
        if (registro > condicion) {
            return 1;
        }
        return 0;
    }

    private void validarCondicion(Tabla tabla, Condicion condicion) {
        String tipo = tabla.getCampos().get(condicion.columna());
        if (tipo == null) {
            throw new IllegalArgumentException("Campo inexistente en WHERE: " + condicion.columna());
        }

        int cantidadValores = condicion.operador() == Condicion.Operador.ENTRE ? 2 : 1;
        if (condicion.valores() == null || condicion.valores().size() != cantidadValores) {
            throw new IllegalArgumentException("Cantidad de valores incorrecta en WHERE.");
        }

        if (condicion.operador() != Condicion.Operador.IGUAL
                && !tipo.equalsIgnoreCase("INT") && !tipo.equalsIgnoreCase("REAL")) {
            throw new IllegalArgumentException("Los operadores de rango solo se permiten sobre columnas numéricas.");
        }

        for (Object valor : condicion.valores()) {
            boolean tipoCorrecto = switch (tipo.toUpperCase()) {
                case "INT" -> valor instanceof Integer;
                case "TEXT" -> valor instanceof String;
                case "REAL" -> valor instanceof Double;
                case "BOOLEAN" -> valor instanceof Boolean;
                default -> false;
            };

            if (!tipoCorrecto) {
                throw new IllegalArgumentException("El valor de WHERE no corresponde al tipo " + tipo + " de la columna " + condicion.columna());
            }
        }
    }

    private void validarColumnasSeleccionadas(
            LinkedHashMap<String, String> campos,
            List<String> columnas) {
        for (int indice = 0; indice < columnas.size(); indice++) {
            String columna = columnas.get(indice);
            if (!campos.containsKey(columna)) {
                throw new IllegalArgumentException("Campo inexistente: " + columna);
            }

            for (int siguiente = indice + 1; siguiente < columnas.size(); siguiente++) {
                if (columna.equals(columnas.get(siguiente))) {
                    throw new IllegalArgumentException("La consulta contiene columnas repetidas.");
                }
            }
        }
    }

    private List<String> obtenerNombresColumnas(LinkedHashMap<String, String> campos) {
        List<String> columnas = new ArrayList<>();
        for (var entrada : campos.entrySet()) {
            columnas.add(entrada.getKey());
        }
        return columnas;
    }

    private String obtenerColumnaClave(LinkedHashMap<String, String> campos) {
        for (var entrada : campos.entrySet()) {
            return entrada.getKey();
        }
        throw new IllegalArgumentException("La tabla no tiene columnas.");
    }

    private Tabla obtenerTabla(String nombre) {
        Tabla tabla = tablas.get(nombre);

        if (tabla == null) {
            throw new IllegalArgumentException("La tabla no existe: " + nombre);
        }

        return tabla;
    }

    private Resultado resultadoOperacion(String mensaje) {
        return new Resultado(true, mensaje, List.of(), List.of());
    }

    private Resultado resultadoConsulta(
            String mensaje,
            List<String> columnas,
            List<LinkedHashMap<String, Object>> filas) {
        return new Resultado(true, mensaje, columnas, filas);
    }

    private Resultado resultadoError(String mensaje) {
        String detalle = mensaje == null ? "Se produjo un error al ejecutar el comando." : mensaje;
        return new Resultado(false, detalle, List.of(), List.of());
    }

    private void guardar(Tabla tabla) throws IOException {
        try {
            persistencia.guardar(tabla);
        } catch (IOException e) {
            // El disco no se actualizó: volver a la última versión guardada
            String nombre = tabla.getNombreTabla();
            tablas.put(nombre, persistencia.cargar(nombre));
            throw e;
        }
    }
}
