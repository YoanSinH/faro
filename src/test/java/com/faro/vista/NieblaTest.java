package com.faro.vista;

import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NieblaTest {

    private final Tablero tablero = Tablero.desde(List.of(
            ".........",
            ".........",
            ".........",
            ".........",
            "B........",
            ".........",
            ".........",
            ".........",
            "........F"));

    @Test
    @DisplayName("la base y tres celdas a la redonda se ven desde el principio")
    void baseSiempreVisible() {
        Set<Posicion> vistas = Niebla.visibles(tablero, tablero.base(), Set.of());

        assertTrue(vistas.contains(tablero.base()));
        assertTrue(vistas.contains(new Posicion(4, 3)));
        assertFalse(vistas.contains(new Posicion(4, 4)));
    }

    @Test
    @DisplayName("el faro lejano no se ve hasta que algo lo ilumina")
    void faroOcultoAlPrincipio() {
        Set<Posicion> vistas = Niebla.visibles(tablero, tablero.base(), Set.of());

        assertFalse(vistas.contains(new Posicion(8, 8)));
    }

    @Test
    @DisplayName("un faro encendido abre un radio de tres celdas")
    void faroIlumina() {
        Set<Posicion> vistas = Niebla.visibles(tablero, tablero.base(), Set.of(new Posicion(6, 6)));

        assertTrue(vistas.contains(new Posicion(6, 6)));
        assertTrue(vistas.contains(new Posicion(8, 8)));
    }
}
