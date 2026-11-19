package com.faro.io;

import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Objetivo;
import com.faro.modelo.Tablero;

import java.util.List;

/** La forma que tiene un nivel en el archivo JSON. */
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

    public record ObjetivoDto(int faros, boolean volverALaBase) {
    }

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
