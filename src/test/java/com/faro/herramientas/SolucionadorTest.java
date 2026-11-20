package com.faro.herramientas;

import com.faro.io.LectorNiveles;
import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Objetivo;
import com.faro.modelo.Tablero;
import com.faro.motor.Estado;
import com.faro.motor.Interprete;
import com.faro.motor.Resultado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolucionadorTest {

    private final List<Nivel> niveles = new LectorNiveles().cargarTodos();

    @Test
    @DisplayName("los seis niveles tienen solucion y coincide con el optimo declarado")
    void todosResolubles() {
        for (Nivel nivel : niveles) {
            Optional<Solucionador.Solucion> solucion = new Solucionador(nivel).resolver();

            assertTrue(solucion.isPresent(), "el nivel " + nivel.id() + " no tiene solucion");
            assertEquals(nivel.optimo(), solucion.get().pasos(),
                    "el optimo del nivel " + nivel.id() + " no coincide con la solucion mas corta");
            assertTrue(solucion.get().energiaUsada() <= nivel.energia(),
                    "el nivel " + nivel.id() + " no entra en su energia");
        }
    }

    @Test
    @DisplayName("la solucion que encuentra el solucionador gana al ejecutarse")
    void laSolucionGana() {
        for (Nivel nivel : niveles) {
            Solucionador.Solucion solucion = new Solucionador(nivel).resolver().orElseThrow();
            Resultado resultado = new Interprete(nivel, Programas.desdeAcciones(solucion.acciones()))
                    .ejecutar();

            assertEquals(Estado.EXITO, resultado.estado(), "el nivel " + nivel.id() + " fallo");
        }
    }

    @Test
    @DisplayName("un nivel con energia insuficiente no tiene solucion")
    void nivelImposible() {
        Nivel imposible = new Nivel(99, "imposible", "",
                Tablero.desde(List.of("B.....F")), Direccion.E, 2, 10, 6,
                new Objetivo(1, true));

        assertTrue(new Solucionador(imposible).resolver().isEmpty());
    }
}
