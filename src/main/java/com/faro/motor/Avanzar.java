package com.faro.motor;

/** Mueve el farero una celda hacia donde mira. Cuesta 1 de energia. */
public record Avanzar() implements Instruccion {

    public static final Avanzar INSTANCIA = new Avanzar();

    @Override
    public void ejecutar(Contexto contexto) {
        contexto.avanzar();
    }

    @Override
    public String texto() {
        return "avanzar";
    }
}
