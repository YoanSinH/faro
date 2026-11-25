package com.faro.motor;

import java.util.List;

/**
 * Como salio una ejecucion completa, con la traza de los pasos.
 *
 * <p>Reune en un solo objeto lo que necesita la pantalla de fin de nivel: el estado, el gasto
 * de energia, el tamano del programa y los eventos. Con esos datos se calcula el puntaje sin
 * volver a ejecutar nada.</p>
 *
 * @param estado          estado final de la ejecucion
 * @param pasos           cantidad de instrucciones atomicas ejecutadas
 * @param energiaUsada    energia consumida
 * @param bloques         bloques que ocupa el programa
 * @param eventos         traza completa, un evento por paso atomico
 * @param farosEncendidos faros encendidos al terminar
 */
public record Resultado(Estado estado, int pasos, int energiaUsada, int bloques,
                        List<Evento> eventos, int farosEncendidos) {

    /**
     * Indica si la ejecucion gano el nivel.
     *
     * @return {@code true} si el estado final es exito
     */
    public boolean gano() {
        return estado.gano();
    }
}
