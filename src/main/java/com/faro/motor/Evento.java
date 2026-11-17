package com.faro.motor;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;

/** Un paso atomico ejecutado, con el estado del mundo justo despues. */
public record Evento(int numero, String instruccion, Posicion posicion, Direccion direccion,
                     int energiaRestante, int farosEncendidos) {

    @Override
    public String toString() {
        return String.format("%2d. %-12s -> %s %s | energia %2d | faros %d",
                numero, instruccion, posicion, direccion.codigo(), energiaRestante, farosEncendidos);
    }
}
