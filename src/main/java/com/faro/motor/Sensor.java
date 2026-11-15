package com.faro.motor;

/** Las tres preguntas que el programa le puede hacer al mundo antes de decidir. */
public enum Sensor {

    OBSTACULO_ADELANTE("obstaculo adelante"),
    FARO_ADELANTE("faro adelante"),
    BATERIA_BAJA("bateria baja");

    private final String etiqueta;

    Sensor(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public boolean evaluar(Contexto contexto) {
        return switch (this) {
            case OBSTACULO_ADELANTE -> contexto.obstaculoAdelante();
            case FARO_ADELANTE -> contexto.faroApagadoAdelante();
            case BATERIA_BAJA -> contexto.bateriaBaja();
        };
    }
}
