package com.faro.vista;

import com.faro.modelo.Nivel;

import java.util.List;

/**
 * Lo que una pantalla necesita de la aplicacion: los datos y el cambio de pantalla.
 *
 * <p>Las pantallas dependen de esta interfaz y no de la clase concreta, de modo que se pueden
 * construir y probar sin levantar una ventana.</p>
 */
public interface Navegacion {

    /**
     * Devuelve los niveles cargados.
     *
     * @return la lista de niveles en orden
     */
    List<Nivel> niveles();

    /**
     * Devuelve el progreso de la partida.
     *
     * @return la sesion con marcas y ranking
     */
    Sesion sesion();

    /**
     * Muestra el menu principal.
     */
    void mostrarMenu();

    /**
     * Muestra la seleccion de niveles.
     */
    void mostrarNiveles();

    /**
     * Abre un nivel.
     *
     * @param nivel nivel que se quiere jugar
     */
    void jugar(Nivel nivel);

    /**
     * Muestra el ranking.
     */
    void mostrarRanking();

    /**
     * Muestra las instrucciones.
     */
    void mostrarAyuda();
}
