package com.faro.motor;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;

/**
 * Un paso atomico ejecutado, con el estado del mundo justo despues.
 *
 * <p>La traza completa es lo que permite a la interfaz resaltar el bloque activo y al jugador
 * entender en que paso se rompio el plan. Tambien es la base de las pruebas que verifican el
 * orden de las acciones.</p>
 *
 * @param numero           numero de paso dentro de la ejecucion, desde 1
 * @param instruccion      nombre del bloque ejecutado
 * @param posicion         posicion del farero despues del paso
 * @param direccion        orientacion del farero despues del paso
 * @param energiaRestante  energia que queda
 * @param farosEncendidos  cantidad de faros encendidos hasta ese momento
 */
public record Evento(int numero, String instruccion, Posicion posicion, Direccion direccion,
                     int energiaRestante, int farosEncendidos) {

    /**
     * Devuelve el evento en una linea, pensada para la consola y los registros.
     *
     * @return el texto con el paso, la posicion, la energia y los faros
     */
    @Override
    public String toString() {
        return String.format("%2d. %-12s -> %s %s | energia %2d | faros %d",
                numero, instruccion, posicion, direccion.codigo(), energiaRestante, farosEncendidos);
    }
}
