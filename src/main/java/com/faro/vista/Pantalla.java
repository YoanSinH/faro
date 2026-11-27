package com.faro.vista;

import javafx.scene.Parent;

/**
 * Una pantalla de la aplicacion.
 *
 * <p>Cada pantalla construye su propio arbol de nodos y lo devuelve ya armado: la aplicacion
 * se encarga de envolverlo en una escena con la hoja de estilos.</p>
 */
public interface Pantalla {

    /**
     * Devuelve la raiz del arbol de nodos de la pantalla.
     *
     * @return el nodo raiz, listo para colgarse de una escena
     */
    Parent raiz();

    /**
     * Devuelve el nombre de la pantalla, que se usa en el titulo de la ventana.
     *
     * @return el nombre corto de la pantalla
     */
    String nombre();
}
