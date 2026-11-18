package com.faro.motor;

import com.faro.modelo.Nivel;
import com.faro.modelo.Posicion;
import com.faro.soporte.Constructores;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterpreteTest {

    @Test
    @DisplayName("ejecuta de a una instruccion por vez y termina en exito")
    void pasoAPaso() {
        Nivel nivel = Constructores.nivelSinVuelta(".B..F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Avanzar.INSTANCIA,
                Encender.INSTANCIA, Girar.IZQUIERDA, Girar.IZQUIERDA,
                Avanzar.INSTANCIA, Avanzar.INSTANCIA);

        Interprete interprete = new Interprete(nivel, programa);
        assertEquals(Estado.EN_CURSO, interprete.estado());

        assertEquals(Estado.EN_CURSO, interprete.paso());
        assertEquals(new Posicion(0, 2), interprete.contexto().posicion());

        Resultado resultado = interprete.ejecutar();

        assertEquals(Estado.EXITO, resultado.estado());
        assertEquals(1, resultado.farosEncendidos());
        assertTrue(resultado.gano());
    }

    @Test
    @DisplayName("la traza guarda un evento por instruccion atomica")
    void eventos() {
        Nivel nivel = Constructores.nivelSinVuelta(".B.F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Encender.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.EXITO, resultado.estado());
        assertEquals(2, resultado.eventos().size());
        assertEquals("encender", resultado.eventos().get(1).instruccion());
    }

    @Test
    @DisplayName("un choque detiene la ejecucion en el bloque que fallo")
    void choque() {
        Nivel nivel = Constructores.nivel(".B.#F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Avanzar.INSTANCIA, Avanzar.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.CHOQUE, resultado.estado());
        assertEquals(2, resultado.pasos());
        assertEquals(new Posicion(0, 2), resultado.eventos().get(0).posicion());
    }

    @Test
    @DisplayName("sin energia la ejecucion se corta")
    void sinEnergia() {
        Nivel nivel = Constructores.nivelConEnergia(2, "B.....F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Avanzar.INSTANCIA,
                Avanzar.INSTANCIA, Avanzar.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.SIN_ENERGIA, resultado.estado());
        assertEquals(2, resultado.energiaUsada());
    }

    @Test
    @DisplayName("si el programa termina sin cumplir el objetivo, no es exito")
    void programaIncompleto() {
        Nivel nivel = Constructores.nivel(".B..F");
        Programa programa = Programa.de(Avanzar.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.PROGRAMA_INCOMPLETO, resultado.estado());
        assertFalse(resultado.gano());
    }

    @Test
    @DisplayName("un programa vacio no gana")
    void programaVacio() {
        Nivel nivel = Constructores.nivel(".B.F");

        Resultado resultado = new Interprete(nivel, Programa.de()).ejecutar();

        assertEquals(Estado.PROGRAMA_INCOMPLETO, resultado.estado());
    }

    @Test
    @DisplayName("con 'volver a la base' encender los faros no alcanza")
    void exigeVolverALaBase() {
        Nivel nivel = Constructores.nivel(".B..F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Avanzar.INSTANCIA, Encender.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.PROGRAMA_INCOMPLETO, resultado.estado());
        assertEquals(1, resultado.farosEncendidos());
    }

    @Test
    @DisplayName("volver a la base despues de encender cierra el nivel")
    void vueltaALaBase() {
        Nivel nivel = Constructores.nivel(".B.F");
        Programa programa = Programa.de(Avanzar.INSTANCIA, Encender.INSTANCIA,
                Girar.IZQUIERDA, Girar.IZQUIERDA, Avanzar.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.EXITO, resultado.estado());
        assertEquals(new Posicion(0, 1), resultado.eventos().get(4).posicion());
    }

    @Test
    @DisplayName("un bucle dentro del interprete se ejecuta y se cuenta")
    void bucle() {
        Nivel nivel = Constructores.nivelSinVuelta(".B...F");
        Programa programa = Programa.de(Repetir.de(3, Avanzar.INSTANCIA), Encender.INSTANCIA);

        Resultado resultado = new Interprete(nivel, programa).ejecutar();

        assertEquals(Estado.EXITO, resultado.estado());
        assertEquals(4, resultado.pasos());
        assertEquals(3, resultado.bloques());
    }
}
