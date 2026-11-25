package com.faro.modelo;

/**
 * Las cuatro direcciones en las que puede mirar el farero.
 *
 * <p>El orden de las constantes es circular (norte, este, sur, oeste), de modo que girar a la
 * izquierda o a la derecha equivale a retroceder o avanzar una posicion dentro del arreglo.
 * Esa decision evita cuatro {@code switch} distintos repartidos por el codigo.</p>
 */
public enum Direccion {

    /** Hacia arriba en el mapa: la fila disminuye. */
    N(-1, 0, "N"),

    /** Hacia la derecha en el mapa: la columna aumenta. */
    E(0, 1, "E"),

    /** Hacia abajo en el mapa: la fila aumenta. */
    S(1, 0, "S"),

    /** Hacia la izquierda en el mapa: la columna disminuye. */
    O(0, -1, "O");

    private final int fila;
    private final int columna;
    private final String codigo;

    /**
     * Construye una direccion con su desplazamiento y su codigo de una letra.
     *
     * @param fila    desplazamiento vertical al avanzar
     * @param columna desplazamiento horizontal al avanzar
     * @param codigo  letra que representa la direccion en los archivos de nivel
     */
    Direccion(int fila, int columna, String codigo) {
        this.fila = fila;
        this.columna = columna;
        this.codigo = codigo;
    }

    /**
     * Devuelve el desplazamiento vertical de un paso.
     *
     * @return -1, 0 o 1 segun la direccion
     */
    public int fila() {
        return fila;
    }

    /**
     * Devuelve el desplazamiento horizontal de un paso.
     *
     * @return -1, 0 o 1 segun la direccion
     */
    public int columna() {
        return columna;
    }

    /**
     * Devuelve la letra con la que la direccion se escribe en los archivos de nivel.
     *
     * @return una letra mayuscula entre {@code N}, {@code E}, {@code S} y {@code O}
     */
    public String codigo() {
        return codigo;
    }

    /**
     * Devuelve la direccion que queda al girar 90 grados a la izquierda.
     *
     * @return la direccion anterior en el orden circular
     */
    public Direccion izquierda() {
        return values()[Math.floorMod(ordinal() - 1, 4)];
    }

    /**
     * Devuelve la direccion que queda al girar 90 grados a la derecha.
     *
     * @return la direccion siguiente en el orden circular
     */
    public Direccion derecha() {
        return values()[(ordinal() + 1) % 4];
    }

    /**
     * Devuelve la direccion opuesta, es decir, media vuelta.
     *
     * @return la direccion a 180 grados
     */
    public Direccion opuesta() {
        return values()[(ordinal() + 2) % 4];
    }

    /**
     * Interpreta la direccion escrita en un archivo de nivel.
     *
     * @param codigo letra o nombre de la direccion, sin distinguir mayusculas
     * @return la direccion correspondiente
     * @throws IllegalArgumentException si el codigo no corresponde a ninguna direccion
     */
    public static Direccion desdeCodigo(String codigo) {
        for (Direccion d : values()) {
            if (d.codigo.equalsIgnoreCase(codigo) || d.name().equalsIgnoreCase(codigo)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Direccion desconocida: " + codigo);
    }
}
