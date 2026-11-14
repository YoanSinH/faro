package com.faro.modelo;

/**
 * Un nivel completo: el tablero, la posicion inicial, los dos presupuestos (energia y bloques)
 * y el objetivo. Es inmutable y se construye desde JSON.
 */
public record Nivel(int id,
                    String nombre,
                    String descripcion,
                    Tablero tablero,
                    Direccion direccionInicial,
                    int energia,
                    int bloques,
                    int optimo,
                    Objetivo objetivo) {

    public Nivel {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del nivel debe ser positivo");
        }
        if (energia <= 0) {
            throw new IllegalArgumentException("La energia debe ser positiva");
        }
        if (bloques <= 0) {
            throw new IllegalArgumentException("El presupuesto de bloques debe ser positivo");
        }
        if (optimo <= 0 || optimo > bloques) {
            throw new IllegalArgumentException("El optimo debe estar entre 1 y el presupuesto de bloques");
        }
        if (objetivo.faros() != tablero.faros().size()) {
            throw new IllegalArgumentException("El objetivo pide " + objetivo.faros()
                    + " faros y el mapa tiene " + tablero.faros().size());
        }
    }

    public Posicion inicio() {
        return tablero.inicio();
    }

    /** Constructor corto para los niveles que no necesitan descripcion (pruebas, prototipos). */
    public Nivel(int id, String nombre, Tablero tablero, Direccion direccionInicial,
                 int energia, int bloques, int optimo, Objetivo objetivo) {
        this(id, nombre, "", tablero, direccionInicial, energia, bloques, optimo, objetivo);
    }
}
