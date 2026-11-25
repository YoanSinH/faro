package com.faro.modelo;

/**
 * Una celda del tablero, en coordenadas de fila y columna.
 *
 * <p>La fila crece hacia abajo y la columna hacia la derecha, igual que en la mayoria de las
 * grillas. Se implementa como registro para obtener igualdad por valor sin escribir codigo.</p>
 *
 * @param fila    indice de la fila, desde cero
 * @param columna indice de la columna, desde cero
 */
public record Posicion(int fila, int columna) {

    /**
     * Devuelve la posicion que resulta de dar un paso en la direccion indicada.
     *
     * <p>No valida los limites del tablero: esa comprobacion corresponde a
     * {@link Tablero#dentro(Posicion)}.</p>
     *
     * @param direccion direccion en la que se avanza
     * @return una posicion nueva, sin modificar la actual
     */
    public Posicion mas(Direccion direccion) {
        return new Posicion(fila + direccion.fila(), columna + direccion.columna());
    }

    /**
     * Devuelve la posicion en formato compacto, util para mensajes y trazas.
     *
     * @return el texto {@code (fila,columna)}
     */
    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
