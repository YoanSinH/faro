package com.faro.motor;

/** Cambia la orientacion 90 grados, sin moverse. No cuesta energia. */
public record Girar(Sentido sentido) implements Instruccion {

    public enum Sentido { IZQUIERDA, DERECHA }

    public static final Girar IZQUIERDA = new Girar(Sentido.IZQUIERDA);
    public static final Girar DERECHA = new Girar(Sentido.DERECHA);

    @Override
    public void ejecutar(Contexto contexto) {
        contexto.girar(sentido == Sentido.IZQUIERDA
                ? contexto.direccion().izquierda()
                : contexto.direccion().derecha());
    }

    @Override
    public String texto() {
        return sentido == Sentido.IZQUIERDA ? "girar izq" : "girar der";
    }
}
