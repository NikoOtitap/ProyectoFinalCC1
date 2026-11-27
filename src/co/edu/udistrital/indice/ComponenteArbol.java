/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package co.edu.udistrital.indice;

import co.edu.udistrital.tablas.Elemento;

/**
 *
 * @author USER
 */

public interface ComponenteArbol {

    ComponenteArbol insertar(Elemento valor);

    Elemento buscar(int valor);

    ComponenteArbol eliminar(int valor);
}

