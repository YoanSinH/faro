package com.faro.motor;

/**
 * Las tres preguntas que el programa le puede hacer al mundo antes de decidir.
 *
 * <p>Cada constante sabe evaluarse contra el {@link Contexto}, de modo que el condicional no
 * conoce ningun detalle del tablero: solo le pide al sensor un booleano.</p>
 */
public enum Sensor {

    /** Hay agua, roca o borde en la celda de enfrente. */
    OBSTACULO_ADELANTE("obstaculo adelante"),

    /** Hay un faro apagado en la celda de enfrente. */
    FARO_ADELANTE("faro adelante"),

    /** Queda menos de un cuarto de la energia inicial. */
    BATERIA_BAJA("bateria baja");

    private final String etiqueta;

    /**
     * Construye el sensor con el texto que se muestra en el bloque.
     *
     * @param etiqueta nombre legible del sensor
     */
    Sensor(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el nombre legible del sensor.
     *
     * @return el texto del sensor
     */
    public String etiqueta() {
        return etiqueta;
    }

    /**
     * Evalua el sensor contra el estado actual de la partida.
     *
     * @param contexto estado del juego que se consulta
     * @return {@code true} si la condicion se cumple
     */
    public boolean evaluar(Contexto contexto) {
        return switch (this) {
            case OBSTACULO_ADELANTE -> contexto.obstaculoAdelante();
            case FARO_ADELANTE -> contexto.faroApagadoAdelante();
            case BATERIA_BAJA -> contexto.bateriaBaja();
        };
    }
}
