package com.faro.puntaje;

/**
 * La formula de puntaje aprobada en la propuesta.
 *
 * <p>{@code puntaje = 1000 - (intentos fallidos x 50) - ((bloques - optimo) x 10)
 * + (energia restante / inicial x 200)}, con un piso de 100 puntos por nivel completado. La
 * formula premia la economia del programa y no la velocidad, porque el juego no tiene reloj.</p>
 */
public final class Puntaje {

    /** Puntos que otorga completar un nivel. */
    public static final int BASE = 1_000;

    /** Piso de puntos que se otorga por un nivel completado. */
    public static final int MINIMO = 100;

    /** Descuento por cada intento fallido. */
    public static final int POR_INTENTO_FALLIDO = 50;

    /** Descuento por cada bloque de mas sobre el optimo. */
    public static final int POR_BLOQUE_DE_MAS = 10;

    /** Bono maximo por terminar con la energia intacta. */
    public static final int BONO_ENERGIA = 200;

    /**
     * Clase de utilidades: no se instancia.
     */
    private Puntaje() {
    }

    /**
     * Calcula el puntaje de un nivel completado.
     *
     * @param bloquesUsados   bloques que ocupo el programa
     * @param optimo          menor cantidad de bloques conocida para el nivel
     * @param intentosFallidos cantidad de ejecuciones que no terminaron en exito
     * @param energiaRestante energia que quedo al terminar
     * @param energiaInicial  energia con la que arranco el nivel
     * @return el puntaje, nunca menor que {@link #MINIMO}
     * @throws IllegalArgumentException si la energia inicial no es positiva
     */
    public static int calcular(int bloquesUsados, int optimo, int intentosFallidos,
                               int energiaRestante, int energiaInicial) {
        if (energiaInicial <= 0) {
            throw new IllegalArgumentException("La energia inicial debe ser positiva");
        }
        int bloquesDeMas = Math.max(0, bloquesUsados - optimo);
        int bono = Math.round(BONO_ENERGIA * (energiaRestante / (float) energiaInicial));
        int total = BASE
                - intentosFallidos * POR_INTENTO_FALLIDO
                - bloquesDeMas * POR_BLOQUE_DE_MAS
                + bono;
        return Math.max(MINIMO, total);
    }

    /**
     * Calcula las estrellas que corresponden a una partida.
     *
     * <p>Una estrella por completar, dos por completar sin fallos y tres por completar sin
     * fallos conservando el 60 por ciento de la energia inicial.</p>
     *
     * @param completado      indica si se gano el nivel
     * @param intentosFallidos cantidad de intentos que no terminaron en exito
     * @param energiaRestante energia que quedo al terminar
     * @param energiaInicial  energia con la que arranco el nivel
     * @return de 0 a 3 estrellas
     */
    public static int estrellas(boolean completado, int intentosFallidos,
                                int energiaRestante, int energiaInicial) {
        if (!completado) {
            return 0;
        }
        if (intentosFallidos > 0) {
            return 1;
        }
        return energiaRestante * 100 >= energiaInicial * 60 ? 3 : 2;
    }
}
