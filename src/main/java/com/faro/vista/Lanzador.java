package com.faro.vista;

import javafx.application.Application;

/**
 * Arranca la interfaz sin que la clase principal extienda de {@link Application}.
 *
 * <p>JavaFX se niega a iniciar cuando la clase principal hereda de Application y las librerias
 * estan en el classpath en lugar del module path. Esta clase intermedia permite ejecutar el
 * juego con {@code mvn exec:java} ademas del arranque normal con {@code mvn javafx:run}.</p>
 */
public final class Lanzador {

    /** Clase de arranque: no se instancia. */
    private Lanzador() {
    }

    /**
     * Inicia la aplicacion JavaFX.
     *
     * @param args argumentos de linea de comandos; se reenvian a la aplicacion
     */
    public static void main(String[] args) {
        Application.launch(FaroApp.class, args);
    }
}
