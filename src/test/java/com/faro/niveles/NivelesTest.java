package com.faro.niveles;

import com.faro.io.LectorNiveles;
import com.faro.modelo.Nivel;
import com.faro.motor.Estado;
import com.faro.motor.Interprete;
import com.faro.motor.Programa;
import com.faro.motor.Resultado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NivelesTest {

    private final List<Nivel> niveles = new LectorNiveles().cargarTodos();

    @Test
    @DisplayName("cada nivel se gana con su programa de referencia")
    void programasDeReferencia() {
        for (Nivel nivel : niveles) {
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
        for (Nivel nivel : niveles) {
            assertEquals(nivel.optimo(), ProgramasDeReferencia.de(nivel.id()).bloques(),
                    "el optimo del nivel " + nivel.id() + " no coincide con su programa de referencia");
        }
    }

    @Test
    @DisplayName("el programa de referencia gana con tres estrellas")
    void tresEstrellas() {
        for (Nivel nivel : niveles) {
            Resultado resultado = new Interprete(nivel, ProgramasDeReferencia.de(nivel.id())).ejecutar();
            int restante = nivel.energia() - resultado.energiaUsada();

            assertEquals(3, com.faro.puntaje.Puntaje.estrellas(true, 0, restante, nivel.energia()),
                    "el nivel " + nivel.id() + " no llega a tres estrellas con la ruta optima");
        }
    }

    @Test
    @DisplayName("los niveles suben de dificultad en cantidad de bloques")
    void curvaCreciente() {
        for (int i = 1; i < niveles.size(); i++) {
            assertTrue(niveles.get(i).optimo() > niveles.get(i - 1).optimo(),
                    "el nivel " + niveles.get(i).id() + " no es mas largo que el anterior");
        }
    }
}
