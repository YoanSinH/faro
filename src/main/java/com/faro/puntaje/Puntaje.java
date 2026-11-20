package com.faro.puntaje;

/**
 * La formula aprobada en la propuesta:
 *
 *   puntaje = 1000 - (intentos fallidos x 50) - ((bloques - optimo) x 10) + (energia restante / inicial x 200)
 *
 * con un piso de 100 puntos por nivel completado.
 */
public final class Puntaje {

    public static final int BASE = 1_000;
    public static final int MINIMO = 100;
    public static final int POR_INTENTO_FALLIDO = 50;
    public static final int POR_BLOQUE_DE_MAS = 10;
    public static final int BONO_ENERGIA = 200;

    private Puntaje() {
    }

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

    /** 0 si no se completo; 1 por completar; 2 sin intentos fallidos; 3 con 60% de energia o mas. */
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
