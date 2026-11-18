package com.faro.motor;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;
import com.faro.soporte.Constructores;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CondicionalTest {

    @Test
    @DisplayName("si hay obstaculo adelante ejecuta la rama del 'si'")
    void ramaEntonces() {
        Contexto contexto = Constructores.contexto(".B#");

        Condicional.de(Sensor.OBSTACULO_ADELANTE, List.of(Girar.IZQUIERDA), List.of(Avanzar.INSTANCIA))
                .ejecutar(contexto);

        assertEquals(Direccion.N, contexto.direccion());
        assertEquals(new Posicion(0, 1), contexto.posicion());
    }

    @Test
    @DisplayName("si el sensor no se cumple ejecuta la rama del 'si_no'")
    void ramaSiNo() {
        Contexto contexto = Constructores.contexto(".B.");

        Condicional.de(Sensor.OBSTACULO_ADELANTE, List.of(Girar.IZQUIERDA), List.of(Avanzar.INSTANCIA))
                .ejecutar(contexto);

        assertEquals(new Posicion(0, 2), contexto.posicion());
        assertEquals(Direccion.E, contexto.direccion());
    }

    @Test
    @DisplayName("el sensor de faro detecta el faro apagado de enfrente y deja de verlo al encenderlo")
    void sensorFaro() {
        Contexto contexto = Constructores.contexto(".BF");

        Condicional.de(Sensor.FARO_ADELANTE, List.of(Encender.INSTANCIA), List.of())
                .ejecutar(contexto);

        assertEquals(1, contexto.farosEncendidosTotal());
    }

    @Test
    @DisplayName("el sensor de bateria baja responde cuando queda menos de un cuarto")
    void sensorBateria() {
        Contexto contexto = Constructores.contexto(10, ".B........");
        for (int paso = 0; paso < 8; paso++) {
            contexto.avanzar();
        }

        Condicional.de(Sensor.BATERIA_BAJA, List.of(Girar.IZQUIERDA), List.of(Avanzar.INSTANCIA))
                .ejecutar(contexto);

        assertEquals(Direccion.N, contexto.direccion());
    }

    @Test
    @DisplayName("el presupuesto suma el bloque y las dos ramas")
    void bloques() {
        Condicional condicional = Condicional.de(Sensor.OBSTACULO_ADELANTE,
                List.of(Avanzar.INSTANCIA, Avanzar.INSTANCIA),
                List.of(Girar.DERECHA));

        assertEquals(4, condicional.bloques());
    }

    @Test
    @DisplayName("una condicion sin rama no es valida")
    void validaEntonces() {
        assertThrows(IllegalArgumentException.class,
                () -> Condicional.de(Sensor.OBSTACULO_ADELANTE, List.of(), List.of()));
    }
}
