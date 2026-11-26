package com.faro.vista;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SesionTest {

    private static Path archivo;

    @BeforeAll
    static void prepararArchivo() throws Exception {
        Path carpeta = Files.createTempDirectory("faro-sesion");
        archivo = carpeta.resolve("progreso.json");
        System.setProperty("faro.progreso", archivo.toString());
    }

    @AfterAll
    static void limpiar() throws Exception {
        System.clearProperty("faro.progreso");
        Files.deleteIfExists(archivo);
    }

    @Test
    @DisplayName("guarda la mejor marca del nivel y la recupera al reabrir")
    void guardaYRecupera() {
        Sesion sesion = Sesion.cargar();
        sesion.registrar(3, 2, 900, 18);

        Sesion otra = Sesion.cargar();
        assertEquals(2, otra.estrellas(3));
        assertEquals(900, otra.marca(3).mejorPuntaje);
        assertEquals(18, otra.marca(3).bloques);
    }

    @Test
    @DisplayName("una partida peor no pisa la mejor marca")
    void noEmpeora() {
        Sesion sesion = Sesion.cargar();
        sesion.registrar(4, 3, 1_100, 15);
        sesion.registrar(4, 1, 400, 40);

        assertEquals(3, sesion.estrellas(4));
        assertEquals(1_100, sesion.marca(4).mejorPuntaje);
        assertEquals(15, sesion.marca(4).bloques);
    }

    @Test
    @DisplayName("el ranking ordena de mayor a menor y recorta a diez")
    void rankingOrdenado() {
        Sesion sesion = Sesion.cargar();
        for (int i = 1; i <= 12; i++) {
            sesion.anotarRanking(5, "J" + (i % 10) + "N", i * 100);
        }

        List<Sesion.Registro> top = sesion.ranking(5);

        assertEquals(10, top.size());
        assertEquals(1_200, top.get(0).puntaje);
        assertTrue(top.get(0).puntaje >= top.get(9).puntaje);
    }

    @Test
    @DisplayName("las iniciales se recortan a tres letras y en mayuscula")
    void inicialesNormalizadas() {
        Sesion sesion = Sesion.cargar();
        sesion.anotarRanking(6, "  jcnx  ", 500);

        assertEquals("JCN", sesion.ranking(6).get(0).iniciales);
    }
}
