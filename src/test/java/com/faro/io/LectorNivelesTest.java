package com.faro.io;

import com.faro.modelo.Nivel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LectorNivelesTest {

    private final LectorNiveles lector = new LectorNiveles();

    @Test
    @DisplayName("carga los seis niveles del capitulo 1 en orden")
    void cargaLosSeis() {
        List<Nivel> niveles = lector.cargarTodos();

        assertEquals(6, niveles.size());
        for (int i = 0; i < niveles.size(); i++) {
            assertEquals(i + 1, niveles.get(i).id());
        }
        assertEquals("El primer paso", niveles.get(0).nombre());
        assertEquals("La vuelta larga", niveles.get(5).nombre());
    }

    @Test
    @DisplayName("cada nivel respeta sus propios numeros")
    void nivelesCoherentes() {
        for (Nivel nivel : lector.cargarTodos()) {
            assertTrue(nivel.energia() > 0, "energia del nivel " + nivel.id());
            assertTrue(nivel.optimo() > 0, "optimo del nivel " + nivel.id());
            assertTrue(nivel.optimo() <= nivel.bloques(), "optimo <= bloques en el nivel " + nivel.id());
            assertEquals(nivel.tablero().faros().size(), nivel.objetivo().faros(),
                    "faros del nivel " + nivel.id());
            assertFalse(nivel.descripcion().isBlank(), "descripcion del nivel " + nivel.id());
        }
    }

    @Test
    @DisplayName("un nivel que no existe explota con un mensaje claro")
    void nivelInexistente() {
        assertThrows(NivelInvalidoException.class, () -> lector.cargar(99));
    }
}
