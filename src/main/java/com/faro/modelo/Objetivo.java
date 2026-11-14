package com.faro.modelo;

/** Lo que hay que lograr para ganar: encender todos los faros y, opcionalmente, volver a la base. */
public record Objetivo(int faros, boolean volverALaBase) {

    public Objetivo {
        if (faros <= 0) {
            throw new IllegalArgumentException("El objetivo necesita al menos un faro");
        }
    }
}
