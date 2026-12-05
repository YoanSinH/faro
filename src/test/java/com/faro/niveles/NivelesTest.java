package com.faro.niveles;

import com.faro.herramientas.Programas;
import com.faro.herramientas.Solucionador;
import com.faro.io.LectorNiveles;
import com.faro.modelo.Nivel;
import com.faro.motor.Estado;
import com.faro.motor.Interprete;
import com.faro.motor.Programa;
import com.faro.motor.Resultado;
import com.faro.puntaje.Puntaje;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NivelesTest {

    private final List<Nivel> niveles = new LectorNiveles().cargarTodos();

    /**
     * Niveles del capitulo 1, que son los que tienen programa de referencia escrito a mano.
     *
     * @return los niveles con id menor o igual a seis
     */
    private List<Nivel> capituloUno() {
        return niveles.stream().filter(n -> n.id() <= 6).toList();
    }

    @Test
    @DisplayName("cada nivel del capitulo 1 se gana con su programa de referencia")
    void programasDeReferencia() {
        for (Nivel nivel : capituloUno()) {
            Programa programa = ProgramasDeReferencia.de(nivel.id());
            Resultado resultado = new Interprete(nivel, programa).ejecutar();

            assertEquals(Estado.EXITO, resultado.estado(),
                    "el programa de referencia del nivel " + nivel.id() + " no gana");
            assertTrue(resultado.energiaUsada() <= nivel.energia(),
                    "el programa de referencia del nivel " + nivel.id() + " gasta demasiada energia");
        }
    }

    @Test
    @DisplayName("el programa de referencia usa exactamente el optimo declarado")
    void optimoDeclarado() {
        for (Nivel nivel : capituloUno()) {
            assertEquals(nivel.optimo(), ProgramasDeReferencia.de(nivel.id()).bloques(),
                    "el optimo del nivel " + nivel.id() + " no coincide con su programa de referencia");
        }
    }

    @Test
    @DisplayName("los doce niveles tienen solucion dentro de su energia")
    void todosResolubles() {
        for (Nivel nivel : niveles) {
            var solucion = new Solucionador(nivel).resolver();

            assertTrue(solucion.isPresent(), "el nivel " + nivel.id() + " no tiene solucion");
            assertEquals(nivel.optimo(), solucion.get().pasos(),
                    "el optimo del nivel " + nivel.id() + " no es la solucion mas corta");
            assertTrue(solucion.get().energiaUsada() <= nivel.energia(),
                    "el nivel " + nivel.id() + " no entra en su energia");

            Resultado resultado = new Interprete(nivel, Programas.desdeAcciones(solucion.get().acciones()))
                    .ejecutar();
            assertEquals(Estado.EXITO, resultado.estado(), "el nivel " + nivel.id() + " fallo al ejecutarse");
        }
    }

    @Test
    @DisplayName("la ruta optima deja justo el 60% de la energia para la tercera estrella")
    void tresEstrellas() {
        for (Nivel nivel : niveles) {
            int usada = new Solucionador(nivel).resolver().orElseThrow().energiaUsada();
            int restante = nivel.energia() - usada;

            assertEquals(3, Puntaje.estrellas(true, 0, restante, nivel.energia()),
                    "el nivel " + nivel.id() + " no llega a tres estrellas con la ruta optima");
        }
    }

    @Test
    @DisplayName("dentro de cada capitulo los niveles crecen en bloques")
    void curvaCreciente() {
        List<Nivel> primero = niveles.stream().filter(n -> n.id() >= 1 && n.id() <= 6).toList();
        List<Nivel> segundo = niveles.stream().filter(n -> n.id() >= 7 && n.id() <= 12).toList();

        for (int i = 1; i < primero.size(); i++) {
            assertTrue(primero.get(i).optimo() > primero.get(i - 1).optimo(),
                    "el nivel " + primero.get(i).id() + " no es mas largo que el anterior");
        }
        for (int i = 1; i < segundo.size(); i++) {
            assertTrue(segundo.get(i).optimo() > segundo.get(i - 1).optimo(),
                    "el nivel " + segundo.get(i).id() + " no es mas largo que el anterior");
        }
    }
}
