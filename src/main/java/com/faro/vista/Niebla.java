package com.faro.vista;

import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Calcula que celdas ve el jugador.
 *
 * <p>La niebla es una regla de representacion, no del motor: el estado del juego conoce todo el
 * tablero y la vista decide que mostrar. La base y las celdas cercanas al farero se ven siempre;
 * cada faro encendido ilumina un radio fijo a su alrededor.</p>
 */
public final class Niebla {

    /** Radio de vision alrededor del farero. */
    private static final int RADIO_FARERO = 2;

    /** Radio que abre cada faro encendido. */
    private static final int RADIO_FARO = 3;

    /**
     * Clase de utilidades: no se instancia.
     */
    private Niebla() {
    }

    /**
     * Devuelve las celdas visibles para una posicion y un conjunto de faros encendidos.
     *
     * @param tablero    escenario del nivel
     * @param farero     posicion actual del farero
     * @param encendidos faros encendidos hasta el momento
     * @return conjunto de posiciones visibles
     */
    public static Set<Posicion> visibles(Tablero tablero, Posicion farero, Set<Posicion> encendidos) {
        Set<Posicion> vistas = new LinkedHashSet<>();
        iluminar(tablero, vistas, tablero.base(), RADIO_FARERO + 1);
        iluminar(tablero, vistas, farero, RADIO_FARERO);
        for (Posicion faro : encendidos) {
            iluminar(tablero, vistas, faro, RADIO_FARO);
        }
        return vistas;
    }

    /**
     * Agrega al conjunto las celdas que rodean a un centro.
     *
     * @param tablero destino del calculo
     * @param vistas  conjunto donde se acumulan las celdas
     * @param centro  celda central
     * @param radio   radio en celdas
     */
    private static void iluminar(Tablero tablero, Set<Posicion> vistas, Posicion centro, int radio) {
        for (int f = centro.fila() - radio; f <= centro.fila() + radio; f++) {
            for (int c = centro.columna() - radio; c <= centro.columna() + radio; c++) {
                Posicion p = new Posicion(f, c);
                if (tablero.dentro(p)) {
                    vistas.add(p);
                }
            }
        }
    }
}
