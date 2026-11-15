package com.faro.motor;

/** Enciende el faro de la celda de enfrente. Si no hay faro, no hace nada. No cuesta energia. */
public record Encender() implements Instruccion {

    public static final Encender INSTANCIA = new Encender();

    @Override
    public void ejecutar(Contexto contexto) {
        contexto.encender();
    }

    @Override
    public String texto() {
        return "encender";
    }
}
