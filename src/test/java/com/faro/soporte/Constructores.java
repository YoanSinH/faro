package com.faro.soporte;

import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Objetivo;
import com.faro.modelo.Tablero;
import com.faro.motor.Contexto;

import java.util.List;

/** Atajos para armar tableros y niveles chicos dentro de las pruebas. */
public final class Constructores {

    private Constructores() {
    }

    public static Tablero tablero(String... filas) {
        return Tablero.desde(List.of(filas));
    }

    public static Nivel nivel(String... filas) {
        Tablero tablero = tablero(filas);
        return new Nivel(1, "prueba", "", tablero, Direccion.E, 50, 50, 1,
                new Objetivo(tablero.faros().size(), true));
    }

    public static Nivel nivelConEnergia(int energia, String... filas) {
        Tablero tablero = tablero(filas);
        return new Nivel(1, "prueba", "", tablero, Direccion.E, energia, 50, 1,
                new Objetivo(tablero.faros().size(), true));
    }

    public static Nivel nivelSinVuelta(String... filas) {
        Tablero tablero = tablero(filas);
        return new Nivel(1, "prueba", "", tablero, Direccion.E, 50, 50, 1,
                new Objetivo(tablero.faros().size(), false));
    }

    public static Contexto contexto(String... filas) {
        Tablero tablero = tablero(filas);
        return new Contexto(tablero, tablero.inicio(), Direccion.E, 50);
    }

    public static Contexto contexto(int energia, String... filas) {
        Tablero tablero = tablero(filas);
        return new Contexto(tablero, tablero.inicio(), Direccion.E, energia);
    }
}
