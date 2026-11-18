package com.faro.motor;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;
import com.faro.soporte.Constructores;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InstruccionesTest {

    @Test
    @DisplayName("avanzar mueve una celda y gasta un punto de energia")
    void avanzar() {
        Contexto contexto = Constructores.contexto(".B....", "......");

        assertTrue(contexto.avanzar());

        assertEquals(new Posicion(0, 2), contexto.posicion());
        assertEquals(49, contexto.energiaRestante());
        assertFalse(contexto.huboChoque());
    }

    @Test
    @DisplayName("chocar no mueve al farero ni gasta energia, pero marca el choque")
    void choque() {
        Contexto contexto = Constructores.contexto(".B#...");

        assertFalse(contexto.avanzar());

        assertEquals(new Posicion(0, 1), contexto.posicion());
        assertEquals(50, contexto.energiaRestante());
        assertTrue(contexto.huboChoque());
    }

    @Test
    @DisplayName("chocar contra el borde tambien es choque")
    void choqueContraElBorde() {
        Contexto contexto = Constructores.contexto("B..");

        contexto.girar(Direccion.O);
        assertFalse(contexto.avanzar());
        assertTrue(contexto.huboChoque());
    }

    @Test
    @DisplayName("girar cambia la orientacion sin gastar energia")
    void girar() {
        Contexto contexto = Constructores.contexto(".B.");

        contexto.girar(contexto.direccion().izquierda());
        assertEquals(Direccion.N, contexto.direccion());
        contexto.girar(contexto.direccion().izquierda());
        assertEquals(Direccion.O, contexto.direccion());
        contexto.girar(contexto.direccion().izquierda());
        assertEquals(Direccion.S, contexto.direccion());
        contexto.girar(contexto.direccion().izquierda());
        assertEquals(Direccion.E, contexto.direccion());
        assertEquals(50, contexto.energiaRestante());
    }

    @Test
    @DisplayName("encender enciende el faro de la celda de enfrente")
    void encender() {
        Contexto contexto = Constructores.contexto(".BF");

        assertTrue(contexto.encender());

        assertEquals(1, contexto.farosEncendidosTotal());
        assertTrue(contexto.todosLosFarosEncendidos());
    }

    @Test
    @DisplayName("encender sin faro adelante no hace nada")
    void encenderSinFaro() {
        Contexto contexto = Constructores.contexto(".B..");

        assertFalse(contexto.encender());
        assertEquals(0, contexto.farosEncendidosTotal());
    }

    @Test
    @DisplayName("el mismo faro no se enciende dos veces")
    void encenderDosVeces() {
        Contexto contexto = Constructores.contexto(".BF");

        assertTrue(contexto.encender());
        assertFalse(contexto.encender());
        assertEquals(1, contexto.farosEncendidosTotal());
    }

    @Test
    @DisplayName("los sensores responden al estado del mundo")
    void sensores() {
        Contexto conFaro = Constructores.contexto(".BF");
        assertFalse(conFaro.obstaculoAdelante());
        assertTrue(conFaro.faroApagadoAdelante());

        Contexto contraRoca = Constructores.contexto(".B#");
        assertTrue(contraRoca.obstaculoAdelante());
        assertFalse(contraRoca.faroApagadoAdelante());

        Contexto largo = Constructores.contexto(10, ".B........");
        assertFalse(largo.bateriaBaja());
        for (int paso = 0; paso < 8; paso++) {
            largo.avanzar();
        }
        assertEquals(2, largo.energiaRestante());
        assertTrue(largo.bateriaBaja());
    }
}
