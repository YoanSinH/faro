package com.faro.motor;

/**
 * Mueve al farero una celda hacia donde mira.
 *
 * <p>Es la unica instruccion que consume energia. Si la celda de destino no es transitable, el
 * farero no se mueve, no gasta energia y el contexto queda marcado con un choque.</p>
 */
public record Avanzar() implements Instruccion {

    /** Instancia unica: el bloque no tiene estado y conviene reutilizarlo. */
    public static final Avanzar INSTANCIA = new Avanzar();

    /**
     * Intenta mover al farero una celda.
     *
     * @param contexto estado del juego que la instruccion modifica
     */
    @Override
    public void ejecutar(Contexto contexto) {
        contexto.avanzar();
    }

    /**
     * Devuelve el nombre del bloque.
     *
     * @return siempre {@code "avanzar"}
     */
    @Override
    public String texto() {
        return "avanzar";
    }
}
