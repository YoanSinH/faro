package com.faro.modelo;

/** Una celda del tablero, en coordenadas fila (arriba a abajo) y columna (izquierda a derecha). */
public record Posicion(int fila, int columna) {

    public Posicion mas(Direccion direccion) {
        return new Posicion(fila + direccion.fila(), columna + direccion.columna());
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
