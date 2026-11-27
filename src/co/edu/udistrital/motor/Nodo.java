/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package motorbasededatospfcienciasi;

import java.util.List;

/**
 *
 * @author USER
 */
public class Nodo implements ComponenteArbol {

    private Elemento elemento;
    private Nodo izquierdo;
    private Nodo derecho;
    private int altura = 1;

    public Nodo(Elemento valor) {
        this.elemento = valor;
    }

    public Elemento getElemento() {
        return elemento;
    }

    @Override
    public Elemento buscar(int valor) {

        if (this.elemento.getClave() == valor) {
            return this.elemento;
        }

        if (valor < this.elemento.getClave() && izquierdo != null) {
            return izquierdo.buscar(valor);
        }

        if (derecho != null) {
            return derecho.buscar(valor);
        }

        return null;
    }

    private static int altura(Nodo n) {
        return (n == null) ? 0 : n.altura;
    }

    private void actualizarAltura() {
        altura = 1 + Math.max(altura(izquierdo), altura(derecho));
    }

    private static int factor(Nodo n) {
        return (n == null) ? 0 : altura(n.izquierdo) - altura(n.derecho);
    }

    private Nodo rotarDerecha() {
        Nodo nuevaRaiz = izquierdo;
        izquierdo = nuevaRaiz.derecho;
        nuevaRaiz.derecho = this;
        this.actualizarAltura();      
        nuevaRaiz.actualizarAltura();  
        return nuevaRaiz;
    }

    private Nodo rotarIzquierda() {
        Nodo nuevaRaiz = derecho;
        derecho = nuevaRaiz.izquierdo;
        nuevaRaiz.izquierdo = this;
        this.actualizarAltura();
        nuevaRaiz.actualizarAltura();
        return nuevaRaiz;
    }

    private Nodo balancear() {
        actualizarAltura();
        int fb = factor(this);

        if (fb > 1) {                              
            if (factor(izquierdo) < 0) {           
                izquierdo = izquierdo.rotarIzquierda();
            }
            return rotarDerecha();                 
        }

        if (fb < -1) {                             
            if (factor(derecho) > 0) {             
                derecho = derecho.rotarDerecha();
            }
            return rotarIzquierda();              
        }

        return this;                               
    }

    
    @Override
    public ComponenteArbol insertar(Elemento valor) {

        if (valor.getClave() == this.elemento.getClave()) {
            return this;
        }

        if (valor.getClave() < this.elemento.getClave()) {
            if (izquierdo == null) {
                izquierdo = new Nodo(valor);
            } else {
                izquierdo = (Nodo) izquierdo.insertar(valor);
            }
        } else {
            if (derecho == null) {
                derecho = new Nodo(valor);
            } else {
                derecho = (Nodo) derecho.insertar(valor);
            }
        }

        return balancear();                       
    }

    @Override
    public ComponenteArbol eliminar(int valor) {

        if (valor < this.elemento.getClave()) {
            if (izquierdo != null) {
                izquierdo = (Nodo) izquierdo.eliminar(valor);
            }
        } else if (valor > this.elemento.getClave()) {
            if (derecho != null) {
                derecho = (Nodo) derecho.eliminar(valor);
            }
        } else {
            if (izquierdo == null && derecho == null) {
                return null;
            }
            if (izquierdo == null) {
                return derecho;
            }
            if (derecho == null) {
                return izquierdo;
            }

            Nodo sucesor = derecho;
            while (sucesor.izquierdo != null) {
                sucesor = sucesor.izquierdo;
            }
            this.elemento = sucesor.elemento;
            derecho = (Nodo) derecho.eliminar(sucesor.elemento.getClave());
        }

        return balancear();
    }

    public void inorder(List<Elemento> lista) {
        if (izquierdo != null) {
            izquierdo.inorder(lista);
        }
        lista.add(elemento);
        if (derecho != null) {
            derecho.inorder(lista);
        }
    }

    public Nodo getIzquierdo() {
        return izquierdo;
    }

    public Nodo getDerecho() {
        return derecho;
    }
}
