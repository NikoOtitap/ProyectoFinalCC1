/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tablas;

import indice.ArbolAVL;
import tablas.Elemento;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author USER
 */
public class Tabla {

    private LinkedHashMap<String, String> campos;
    private ArbolAVL arbol;
    private String nombreTabla;

    public Tabla(String nombreTabla, LinkedHashMap<String, String> campos) {

        this.arbol = new ArbolAVL();
        this.campos = campos;
        this.nombreTabla = nombreTabla;
    }

    public void crearCampos(String nombre, String tipo) {

        campos.put(nombre, tipo);
    }

    public void eliminarCampos(String nombre) {

        if (campos.containsKey(nombre)) {

            campos.remove(nombre);

        }
    }

    public ArbolAVL getArbol() {
        return arbol;
    }

    public String getNombreTabla() {
        return nombreTabla;
    }

    public HashMap<String, String> getCampos() {

        return campos;
    }

    public void eliminarElemento(int clave) {

        arbol.eliminar(clave);

    }

    public Elemento buscarElemento(int clave) {

        return arbol.buscar(clave);

    }

    private void validar(String campo, Object valor) {
        String tipo = campos.get(campo);
        if (tipo == null) {
            throw new IllegalArgumentException("Campo inexistente: " + campo);
        }
        boolean ok = switch (tipo.toUpperCase()) {
            case "INT" ->
                valor instanceof Integer;
            case "TEXT" ->
                valor instanceof String;
            case "REAL" ->
                valor instanceof Double;
            case "BOOLEAN" ->
                valor instanceof Boolean;
            default ->
                false;
        };
        if (!ok) {
            throw new IllegalArgumentException(
                    "Tipo inválido para " + campo + ": se esperaba " + tipo);
        }
    }

    public void insertar(int clave, Map<String, Object> datos) {
        if (arbol.buscar(clave) != null) {
            throw new IllegalArgumentException("Clave duplicada: " + clave);
        }

        if (!datos.keySet().equals(camposSinClave())) {
            throw new IllegalArgumentException(
                    "Se esperaban exactamente los campos: " + camposSinClave());
        }
        Elemento e = new Elemento(clave);
        for (var entrada : datos.entrySet()) {
            if (entrada.getValue() == null) {
                throw new IllegalArgumentException("Valor nulo en " + entrada.getKey());
            }
            validar(entrada.getKey(), entrada.getValue());
            e.setValor(entrada.getKey(), entrada.getValue());
        }
        arbol.insertar(e);
    }

    public List<Elemento> inorder() {

        return arbol.inorder();
    }

    public void cargar(List<Elemento> existentes) {
        Set<Integer> claves = new HashSet<>();

        for (Elemento e : existentes) {
            if (!claves.add(e.getClave()) || arbol.buscar(e.getClave()) != null) {
                throw new IllegalArgumentException("Clave duplicada: " + e.getClave());
            }
            for (var entrada : e.getValores().entrySet()) {
                validar(entrada.getKey(), entrada.getValue());
            }
        }
        for (Elemento e : existentes) {
            arbol.insertar(e);
        }
    }

    public void update(List<Elemento> elementos, String campo, Object nuevoValor) {

        String columnaClave = null;

        for (var entrada : campos.entrySet()) {

            columnaClave = entrada.getKey();
            break;
        }

        if (campo.equals(columnaClave)) {
            throw new IllegalArgumentException("No se puede modificar la clave primaria");
        }
        validar(campo, nuevoValor);

        for (Elemento e : arbol.inorder()) {

            e.setValor(campo, nuevoValor);

        }

    }

    private Set<String> camposSinClave() {
        Set<String> sinClave = new LinkedHashSet<>(campos.keySet());
        sinClave.remove(campos.keySet().iterator().next());  
        return sinClave;
    }

}
