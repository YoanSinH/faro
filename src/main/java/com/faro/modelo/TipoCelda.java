package com.faro.modelo;

/**
 * Los cinco tipos de celda del tablero.
 *
 * <p>Cada constante conoce el caracter que la representa en el mapa del nivel y si se puede
 * caminar sobre ella. Agregar un tipo nuevo obliga a definir esas dos cosas, que es exactamente
 * lo que el resto del juego necesita saber.</p>
 */
public enum TipoCelda {

    /** Suelo libre: se camina. */
    TIERRA('.', true),

    /** Agua: bloquea el paso. */
    AGUA('~', false),

    /** Roca: bloquea el paso. */
    ROCA('#', false),

    /** Base del farero: punto de partida y de regreso. */
    BASE('B', true),

    /** Faro: se puede caminar sobre su base y se enciende desde la celda de enfrente. */
    FARO('F', true);

    private final char simbolo;
    private final boolean transitable;

    /**
     * Construye el tipo de celda con su simbolo y su transitabilidad.
     *
     * @param simbolo     caracter que la representa en el mapa
     * @param transitable indica si el farero puede ocupar la celda
     */
    TipoCelda(char simbolo, boolean transitable) {
        this.simbolo = simbolo;
        this.transitable = transitable;
    }

    /**
     * Devuelve el caracter con el que la celda se escribe en el mapa.
     *
     * @return el simbolo del mapa
     */
    public char simbolo() {
        return simbolo;
    }

    /**
     * Indica si el farero puede entrar en una celda de este tipo.
     *
     * @return {@code true} si la celda es transitable
     */
    public boolean transitable() {
        return transitable;
    }

    /**
     * Interpreta el caracter del mapa y devuelve el tipo correspondiente.
     *
     * <p>La arroba se interpreta como tierra porque solo marca la posicion inicial del farero;
     * el tipo de celda lo define el terreno que hay debajo.</p>
     *
     * @param simbolo caracter leido del mapa
     * @return el tipo de celda
     * @throws IllegalArgumentException si el caracter no pertenece al formato
     */
    public static TipoCelda desdeSimbolo(char simbolo) {
        if (simbolo == '@') {
            return TIERRA;
        }
        for (TipoCelda tipo : values()) {
            if (tipo.simbolo == simbolo) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Simbolo de mapa desconocido: '" + simbolo + "'");
    }
}
