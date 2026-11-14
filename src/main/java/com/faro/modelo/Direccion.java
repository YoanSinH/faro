package com.faro.modelo;

/**
 * Las cuatro direcciones en las que puede mirar el farero.
 * El orden N, E, S, O hace que girar a la izquierda y a la derecha sea mover el indice.
 */
public enum Direccion {

    N(-1, 0, "N"),
    E(0, 1, "E"),
    S(1, 0, "S"),
    O(0, -1, "O");

    private final int fila;
    private final int columna;
    private final String codigo;

    Direccion(int fila, int columna, String codigo) {
        this.fila = fila;
        this.columna = columna;
        this.codigo = codigo;
    }

    public int fila() {
        return fila;
    }

    public int columna() {
        return columna;
    }

    public String codigo() {
        return codigo;
    }

    public Direccion izquierda() {
        return values()[Math.floorMod(ordinal() - 1, 4)];
    }

    public Direccion derecha() {
        return values()[(ordinal() + 1) % 4];
    }

    public Direccion opuesta() {
        return values()[(ordinal() + 2) % 4];
    }

    public static Direccion desdeCodigo(String codigo) {
        for (Direccion d : values()) {
            if (d.codigo.equalsIgnoreCase(codigo) || d.name().equalsIgnoreCase(codigo)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Direccion desconocida: " + codigo);
    }
}
