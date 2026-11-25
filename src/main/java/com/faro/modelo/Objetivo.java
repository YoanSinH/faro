package com.faro.modelo;

/**
 * Lo que hay que lograr para ganar un nivel.
 *
 * <p>La cantidad de faros se guarda aparte del tablero porque es la condicion que se valida
 * al leer el archivo: si el mapa tiene tres faros y el objetivo pide cuatro, el nivel esta mal
 * escrito y conviene detectarlo antes de jugarlo.</p>
 *
 * @param faros         cantidad de faros que hay que encender
 * @param volverALaBase indica si ademas hay que regresar a la base
 */
public record Objetivo(int faros, boolean volverALaBase) {

    /**
     * Valida que el objetivo pida al menos un faro.
     *
     * @throws IllegalArgumentException si la cantidad de faros no es positiva
     */
    public Objetivo {
        if (faros <= 0) {
            throw new IllegalArgumentException("El objetivo necesita al menos un faro");
        }
    }
}
