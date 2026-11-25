package com.faro.motor;

/**
 * Enciende el faro que esta en la celda de enfrente.
 *
 * <p>No cuesta energia y no falla si no hay faro: simplemente no hace nada. Esa decision evita
 * que el jugador pierda el nivel por una instruccion de mas y concentra el castigo en el
 * presupuesto de bloques.</p>
 */
public record Encender() implements Instruccion {

    /** Instancia unica: el bloque no tiene estado. */
    public static final Encender INSTANCIA = new Encender();

    /**
     * Enciende el faro de la celda de enfrente, si lo hay y esta apagado.
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    @Override
    public void ejecutar(Contexto contexto) {
        contexto.encender();
    }

    /**
     * Devuelve el nombre del bloque.
     *
     * @return siempre {@code "encender"}
     */
    @Override
    public String texto() {
        return "encender";
    }
}
