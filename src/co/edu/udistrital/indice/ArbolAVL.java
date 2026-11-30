/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.udistrital.indice;

import co.edu.udistrital.tablas.Elemento;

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

    public List<Elemento> buscarRango(Integer limiteInferior,boolean incluirLimiteInferior,Integer limiteSuperior,boolean incluirLimiteSuperior){
        List<Elemento> lista = new ArrayList<>();

        if (limiteInferior != null && limiteSuperior != null
                && limiteInferior > limiteSuperior) {
            return lista;
        }

        buscarRango(raiz, limiteInferior, incluirLimiteInferior, limiteSuperior, incluirLimiteSuperior, lista);
        return lista;
    }

    private void buscarRango(Nodo nodo,Integer limiteInferior,boolean incluirLimiteInferior,Integer limiteSuperior,boolean incluirLimiteSuperior,List<Elemento> lista) {
        if (nodo == null) {
            return;
        }

        int clave = nodo.getElemento().getClave();

        if (limiteInferior == null || clave > limiteInferior) {
            buscarRango(nodo.getIzquierdo(), limiteInferior, incluirLimiteInferior,limiteSuperior, incluirLimiteSuperior, lista);
        }

        boolean cumpleLimiteInferior = limiteInferior == null || clave > limiteInferior || (incluirLimiteInferior && clave == limiteInferior);
        boolean cumpleLimiteSuperior = limiteSuperior == null || clave < limiteSuperior || (incluirLimiteSuperior && clave == limiteSuperior);

        if (cumpleLimiteInferior && cumpleLimiteSuperior) {
            lista.add(nodo.getElemento());
        }

        if (limiteSuperior == null || clave < limiteSuperior) {
            buscarRango(nodo.getDerecho(), limiteInferior, incluirLimiteInferior, limiteSuperior, incluirLimiteSuperior, lista);
        }
    }

    public Nodo getRaiz() {
        return raiz;
    }
}