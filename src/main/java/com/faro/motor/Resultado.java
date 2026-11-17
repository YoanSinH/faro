package com.faro.motor;

import java.util.List;

/** Como salio una ejecucion completa, con la traza de los pasos. */
public record Resultado(Estado estado, int pasos, int energiaUsada, int bloques,
                        List<Evento> eventos, int farosEncendidos) {

    public boolean gano() {
        return estado.gano();
    }
}
