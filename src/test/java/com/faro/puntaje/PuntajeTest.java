package com.faro.puntaje;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PuntajeTest {

    @Test
    @DisplayName("el ejemplo de la propuesta da 1.047 puntos")
    void ejemploDeLaPropuesta() {
        // nivel 3: 8 bloques sobre un optimo de 6, sin fallos, con 8 de 24 de energia
        assertEquals(1_047, Puntaje.calcular(8, 6, 0, 8, 24));
    }

    @Test
    @DisplayName("un programa optimo y sin fallos suma el bono completo")
    void programaOptimo() {
        assertEquals(1_200, Puntaje.calcular(6, 6, 0, 24, 24));
    }

    @Test
    @DisplayName("cada intento fallido cuesta 50 puntos")
    void intentosFallidos() {
        assertEquals(950, Puntaje.calcular(6, 6, 1, 0, 24));
        assertEquals(900, Puntaje.calcular(6, 6, 2, 0, 24));
    }

    @Test
    @DisplayName("nunca baja de 100 puntos")
    void piso() {
        assertEquals(100, Puntaje.calcular(50, 1, 10, 0, 24));
    }

    @Test
    @DisplayName("las estrellas siguen la regla de la propuesta")
    void estrellas() {
        assertEquals(0, Puntaje.estrellas(false, 0, 10, 10));
        assertEquals(1, Puntaje.estrellas(true, 3, 10, 10));
        assertEquals(2, Puntaje.estrellas(true, 0, 5, 10));
        assertEquals(3, Puntaje.estrellas(true, 0, 6, 10));
    }
}
