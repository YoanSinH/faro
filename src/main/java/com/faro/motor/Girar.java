package com.faro.motor;

/**
 * Cambia la orientacion del farero 90 grados, sin moverlo de la celda.
 *
 * <p>No cuesta energia. Su unico dato es el sentido del giro, que se guarda como enumeracion
 * para que el programa pueda dibujarse con un texto legible.</p>
 *
 * @param sentido hacia donde gira el farero
 */
public record Girar(Sentido sentido) implements Instruccion {

    /** Los dos sentidos posibles de giro. */
    public enum Sentido {
        /** Gira 90 grados en sentido antihorario. */
        IZQUIERDA,
        /** Gira 90 grados en sentido horario. */
        DERECHA
    }

    /** Bloque de giro a la izquierda, listo para reutilizar. */
    public static final Girar IZQUIERDA = new Girar(Sentido.IZQUIERDA);

    /** Bloque de giro a la derecha, listo para reutilizar. */
    public static final Girar DERECHA = new Girar(Sentido.DERECHA);

    /**
     * Rota al farero segun el sentido indicado.
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    @Override
    public void ejecutar(Contexto contexto) {
        contexto.girar(sentido == Sentido.IZQUIERDA
                ? contexto.direccion().izquierda()
                : contexto.direccion().derecha());
    }

    /**
     * Devuelve el nombre del bloque.
     *
     * @return {@code "girar izq"} o {@code "girar der"}
     */
    @Override
    public String texto() {
        return sentido == Sentido.IZQUIERDA ? "girar izq" : "girar der";
    }
}
