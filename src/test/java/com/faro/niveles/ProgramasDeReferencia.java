package com.faro.niveles;

import com.faro.motor.Avanzar;
import com.faro.motor.Encender;
import com.faro.motor.Girar;
import com.faro.motor.Instruccion;
import com.faro.motor.Programa;

/**
 * Un programa escrito a mano que resuelve cada nivel del capitulo 1 con exactamente el numero de
 * bloques declarado como optimo. Si alguien cambia un nivel y el programa deja de ganar, la prueba
 * falla: los niveles no se pueden tocar sin volver a mirarlos.
 */
public final class ProgramasDeReferencia {

    private static final Instruccion A = Avanzar.INSTANCIA;
    private static final Instruccion E = Encender.INSTANCIA;
    private static final Instruccion I = Girar.IZQUIERDA;
    private static final Instruccion D = Girar.DERECHA;

    private ProgramasDeReferencia() {
    }

    public static Programa de(int id) {
        return switch (id) {
            case 1 -> Programa.de(A, A, E, I, I, A, A);
            case 2 -> Programa.de(I, A, D, A, A, D, E, D, A, A, I, A);
            case 3 -> Programa.de(A, A, A, E, I, I, A, I, A, E, D, A, A, D, A);
            case 4 -> Programa.de(A, A, E, A, D, A, A, D, A, I, E, D, A, A, D, A, A);
            case 5 -> Programa.de(D, A, A, I, E, A, A, E, A, A, E, I, A, A, I, A, A, A, A);
            case 6 -> Programa.de(I, A, A, D, E, A, A, A, E, D, A, A, E, A, A, D, A, A, A, D, A, A);
            default -> throw new IllegalArgumentException("Sin programa de referencia para el nivel " + id);
        };
    }
}
