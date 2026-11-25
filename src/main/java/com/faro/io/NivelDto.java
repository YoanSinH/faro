package com.faro.io;

import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Objetivo;
import com.faro.modelo.Tablero;

import java.util.List;

/**
 * La forma que tiene un nivel en el archivo JSON.
 *
 * <p>Es un objeto de transferencia: existe solo para que Jackson lea el archivo y luego se
 * convierte en un {@link Nivel} del modelo. Separarlo evita que el modelo dependa de una
 * libreria de serializacion.</p>
 *
 * @param id          numero de nivel
 * @param nombre      nombre visible
 * @param tablero     cantidad de filas declarada, opcional; si viene, debe coincidir con el mapa
 * @param descripcion una linea que explica que se aprende en el nivel
 * @param energia     presupuesto de movimiento
 * @param bloques     presupuesto de bloques
 * @param optimo      menor cantidad de bloques conocida
 * @param objetivo    condicion de victoria
 * @param direccion   orientacion inicial, en letras
 * @param mapa        filas del escenario
 */
public record NivelDto(int id,
                       String nombre,
                       Integer tablero,
                       String descripcion,
                       int energia,
                       int bloques,
                       int optimo,
                       ObjetivoDto objetivo,
                       String direccion,
                       List<String> mapa) {

    /**
     * El objetivo tal como aparece en el archivo.
     *
     * @param faros         cantidad de faros a encender
     * @param volverALaBase indica si hay que regresar a la base
     */
    public record ObjetivoDto(int faros, boolean volverALaBase) {
    }

    /**
     * Convierte el objeto de transferencia en un nivel del modelo.
     *
     * <p>Valida que la cantidad de filas declarada coincida con el mapa, interpreta la
     * direccion y delega el resto de las comprobaciones en el constructor de {@link Nivel}.</p>
     *
     * @return el nivel listo para jugar
     * @throws IllegalArgumentException si el mapa falta o no coincide con lo declarado
     */
    public Nivel aNivel() {
        if (mapa == null || mapa.isEmpty()) {
            throw new IllegalArgumentException("El nivel " + id + " no tiene mapa");
        }
        if (tablero != null && tablero != mapa.size()) {
            throw new IllegalArgumentException("El nivel " + id + " declara un tablero de "
                    + tablero + " filas pero el mapa tiene " + mapa.size());
        }
        Tablero celdas = Tablero.desde(mapa);
        Direccion d = direccion == null ? Direccion.E : Direccion.desdeCodigo(direccion);
        return new Nivel(id, nombre, descripcion == null ? "" : descripcion, celdas, d,
                energia, bloques, optimo,
                new Objetivo(objetivo.faros(), objetivo.volverALaBase()));
    }
}
