/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package motorbasededatospfcienciasi;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author USER
 */
public class Elemento {

    private final int clave;
    private final LinkedHashMap<String, Object> valores = new LinkedHashMap<>();

    public Elemento(int clave) {
        this.clave = clave;
    }

    public int getClave() { return clave; }

    public void setValor(String campo, Object valor) {
        valores.put(campo, valor);
    }

    public Object getValor(String campo) {
        return valores.get(campo);
    }

    public Map<String, Object> getValores() {
        return valores;
    }

    @Override
    public String toString() {
        return clave + " " + valores;
    }
}
