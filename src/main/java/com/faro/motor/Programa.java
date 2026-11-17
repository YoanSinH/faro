package com.faro.motor;

import java.util.ArrayList;
import java.util.List;

/** El programa que arma el jugador: una lista ordenada de bloques. Es dato, no codigo. */
public final class Programa {

    private final List<Instruccion> instrucciones;

    public Programa(List<Instruccion> instrucciones) {
        this.instrucciones = List.copyOf(instrucciones);
    }

    public static Programa de(Instruccion... instrucciones) {
        return new Programa(List.of(instrucciones));
    }

    public List<Instruccion> instrucciones() {
        return instrucciones;
    }

    public int bloques() {
        return instrucciones.stream().mapToInt(Instruccion::bloques).sum();
    }

    public boolean estaVacio() {
        return instrucciones.isEmpty();
    }

    /** Dibuja el programa con sangria, para la consola o para depurar. */
    public String texto() {
        StringBuilder sb = new StringBuilder();
        for (Instruccion instruccion : instrucciones) {
            escribir(sb, instruccion, 0);
        }
        return sb.toString();
    }

    private static void escribir(StringBuilder sb, Instruccion instruccion, int nivel) {
        sb.append("  ".repeat(nivel)).append("- ").append(instruccion.texto()).append(System.lineSeparator());
        for (Instruccion hijo : instruccion.hijos()) {
            escribir(sb, hijo, nivel + 1);
        }
    }

    /** Devuelve los bloques en orden de lectura, sin la jerarquia. */
    public List<Instruccion> aplanar() {
        List<Instruccion> todas = new ArrayList<>();
        for (Instruccion instruccion : instrucciones) {
            todas.add(instruccion);
            todas.addAll(aplanar(instruccion));
        }
        return todas;
    }

    private static List<Instruccion> aplanar(Instruccion instruccion) {
        List<Instruccion> todas = new ArrayList<>();
        for (Instruccion hijo : instruccion.hijos()) {
            todas.add(hijo);
            todas.addAll(aplanar(hijo));
        }
        return todas;
    }
}
