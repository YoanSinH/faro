package com.faro.modelo;

/** Los cinco tipos de celda del tablero y el caracter que los representa en el mapa del nivel. */
public enum TipoCelda {

    TIERRA('.', true),
    AGUA('~', false),
    ROCA('#', false),
    BASE('B', true),
    FARO('F', true);

    private final char simbolo;
    private final boolean transitable;

    TipoCelda(char simbolo, boolean transitable) {
        this.simbolo = simbolo;
        this.transitable = transitable;
    }

    public char simbolo() {
        return simbolo;
    }

    public boolean transitable() {
        return transitable;
    }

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
