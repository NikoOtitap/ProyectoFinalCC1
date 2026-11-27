/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package motorbasededatospfcienciasi;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author USER
 */
public class ArbolAVL implements ComponenteArbol {

    private Nodo raiz;

    @Override
    public ComponenteArbol insertar(Elemento valor) {

        if (raiz == null) {
            raiz = new Nodo(valor);
        } else {
            raiz = (Nodo) raiz.insertar(valor);
        }

        return this;
    }

    @Override
    public Elemento buscar(int valor) {

        if (raiz != null) {

            return raiz.buscar(valor);
        }

        return null;
    }

    @Override
    public ComponenteArbol eliminar(int valor) {

        if (raiz != null) {
            raiz = (Nodo) raiz.eliminar(valor);
        }

        return this;
    }

    public List<Elemento> inorder() {
        
        List<Elemento> lista = new ArrayList<>();
        if (raiz != null) {
            raiz.inorder(lista);
        }
        return lista;
    }

    public Nodo getRaiz() {
        return raiz;
    }
}
