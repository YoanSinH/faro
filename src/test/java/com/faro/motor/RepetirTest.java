package com.faro.motor;

import com.faro.modelo.Posicion;
import com.faro.soporte.Constructores;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RepetirTest {

    @Test
    @DisplayName("repite el cuerpo la cantidad de veces pedida")
    void repiteLasVeces() {
        Contexto contexto = Constructores.contexto(50, ".B........");

        Repetir.de(3, Avanzar.INSTANCIA).ejecutar(contexto);

        assertEquals(new Posicion(0, 4), contexto.posicion());
        assertEquals(47, contexto.energiaRestante());
    }

    @Test
    @DisplayName("el presupuesto cuenta el bloque de control y sus hijos")
    void bloques() {
        Repetir repetir = Repetir.de(2, Avanzar.INSTANCIA, Girar.DERECHA);

        assertEquals(3, repetir.bloques());
    }

    @Test
    @DisplayName("un bucle dentro de otro bucle se cuenta y se ejecuta bien")
    void anidado() {
        Repetir interno = Repetir.de(3, Avanzar.INSTANCIA);
        Repetir externo = Repetir.de(2, interno);
        Contexto contexto = Constructores.contexto(50, ".B..........");

        externo.ejecutar(contexto);

        assertEquals(3, externo.bloques());
        assertEquals(new Posicion(0, 7), contexto.posicion());
    }

    @Test
    @DisplayName("no acepta menos de 2 ni mas de 8 vueltas")
    void validaVueltas() {
        assertThrows(IllegalArgumentException.class, () -> Repetir.de(1, Avanzar.INSTANCIA));
        assertThrows(IllegalArgumentException.class, () -> Repetir.de(9, Avanzar.INSTANCIA));
    }

    @Test
    @DisplayName("no acepta un cuerpo vacio")
    void validaCuerpo() {
        assertThrows(IllegalArgumentException.class, () -> new Repetir(2, List.of()));
    }
}
