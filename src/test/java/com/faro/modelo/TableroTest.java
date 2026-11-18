package com.faro.modelo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TableroTest {

    @Test
    @DisplayName("lee base, inicio y faros del mapa")
    void leeElMapa() {
        Tablero tablero = Tablero.desde(List.of(
                ".....",
                "..F..",
                ".B...",
                "....."));

        assertEquals(new Posicion(2, 1), tablero.base());
        assertEquals(new Posicion(2, 1), tablero.inicio());
        assertEquals(1, tablero.faros().size());
        assertTrue(tablero.faros().contains(new Posicion(1, 2)));
        assertEquals(TipoCelda.BASE, tablero.tipo(new Posicion(2, 1)));
        assertEquals(TipoCelda.FARO, tablero.tipo(new Posicion(1, 2)));
    }

    @Test
    @DisplayName("el '@' marca el inicio y la 'B' la base, aunque sean celdas distintas")
    void inicioSeparadoDeLaBase() {
        Tablero tablero = Tablero.desde(List.of(
                "@....",
                ".....",
                "..B.."));

        assertEquals(new Posicion(0, 0), tablero.inicio());
        assertEquals(new Posicion(2, 2), tablero.base());
        assertEquals(TipoCelda.TIERRA, tablero.tipo(new Posicion(0, 0)));
    }

    @Test
    @DisplayName("fuera del tablero no se puede caminar")
    void fueraDelTablero() {
        Tablero tablero = Tablero.desde(List.of(".B.", "..."));

        assertFalse(tablero.dentro(new Posicion(-1, 0)));
        assertFalse(tablero.dentro(new Posicion(0, 3)));
        assertFalse(tablero.transitable(new Posicion(5, 5)));
        assertEquals(TipoCelda.AGUA, tablero.tipo(new Posicion(9, 9)));
    }

    @Test
    @DisplayName("el agua y la roca no son transitables")
    void aguaYRoca() {
        Tablero tablero = Tablero.desde(List.of(".B~#"));

        assertFalse(tablero.transitable(new Posicion(0, 2)));
        assertFalse(tablero.transitable(new Posicion(0, 3)));
        assertTrue(tablero.transitable(new Posicion(0, 1)));
    }

    @Test
    @DisplayName("un mapa con filas de distinto largo es invalido")
    void filasDesparejas() {
        assertThrows(IllegalArgumentException.class,
                () -> Tablero.desde(List.of("...", "....")));
    }

    @Test
    @DisplayName("un mapa sin base ni inicio es invalido")
    void sinBase() {
        assertThrows(IllegalArgumentException.class,
                () -> Tablero.desde(List.of("...", "...")));
    }

    @Test
    @DisplayName("un mapa con dos bases es invalido")
    void dosBases() {
        assertThrows(IllegalArgumentException.class,
                () -> Tablero.desde(List.of("B.B")));
    }

    @Test
    @DisplayName("un mapa sin faros sirve como grilla, pero no como nivel")
    void sinFaros() {
        Tablero tablero = Tablero.desde(List.of(".B."));
        assertTrue(tablero.faros().isEmpty());

        assertThrows(IllegalArgumentException.class,
                () -> new Nivel(1, "sin faros", tablero, Direccion.E, 10, 10, 1,
                        new Objetivo(1, true)));
    }
}
