package com.faro.motor;

import java.util.ArrayList;
import java.util.List;

/**
 * El programa que arma el jugador: una lista ordenada de bloques.
 *
 * <p>Es dato, no codigo. Esa es la decision central del diseno: como el programa es una
 * estructura de objetos, se puede guardar, dibujar, contar y ejecutar paso a paso sin evaluar
 * texto en ningun momento.</p>
 */
public final class Programa {

    private final List<Instruccion> instrucciones;

    /**
     * Crea un programa a partir de una lista de bloques.
     *
     * @param instrucciones bloques en orden de ejecucion
     */
    public Programa(List<Instruccion> instrucciones) {
        this.instrucciones = List.copyOf(instrucciones);
    }

    /**
     * Crea un programa a partir de los bloques indicados.
     *
     * @param instrucciones bloques en orden de ejecucion
     * @return el programa armado
     */
    public static Programa de(Instruccion... instrucciones) {
        return new Programa(List.of(instrucciones));
    }

    /**
     * Devuelve los bloques del nivel superior del programa.
     *
     * @return lista inmutable de instrucciones
     */
    public List<Instruccion> instrucciones() {
        return instrucciones;
    }

    /**
     * Cuenta los bloques que consume el programa completo.
     *
     * <p>Incluye los bloques de control y los que estan anidados dentro de ellos, que es la
     * cuenta que compara el editor con el presupuesto del nivel.</p>
     *
     * @return la cantidad de bloques del programa
     */
    public int bloques() {
        return instrucciones.stream().mapToInt(Instruccion::bloques).sum();
    }

    /**
     * Indica si el programa no tiene ningun bloque.
     *
     * @return {@code true} si la lista esta vacia
     */
    public boolean estaVacio() {
        return instrucciones.isEmpty();
    }

    /**
     * Dibuja el programa con sangria, para la consola o para depurar.
     *
     * @return el programa en texto, un bloque por linea
     */
    public String texto() {
        StringBuilder sb = new StringBuilder();
        for (Instruccion instruccion : instrucciones) {
            escribir(sb, instruccion, 0);
        }
        return sb.toString();
    }

    /**
     * Escribe un bloque y sus hijos con la sangria correspondiente.
     *
     * @param sb          acumulador de texto
     * @param instruccion bloque que se escribe
     * @param nivel       profundidad de anidamiento
     */
    private static void escribir(StringBuilder sb, Instruccion instruccion, int nivel) {
        sb.append("  ".repeat(nivel)).append("- ").append(instruccion.texto()).append(System.lineSeparator());
        for (Instruccion hijo : instruccion.hijos()) {
            escribir(sb, hijo, nivel + 1);
        }
    }

    /**
     * Devuelve todos los bloques en orden de lectura, sin la jerarquia.
     *
     * @return lista plana de bloques, del primero al ultimo
     */
    public List<Instruccion> aplanar() {
        List<Instruccion> todas = new ArrayList<>();
        for (Instruccion instruccion : instrucciones) {
            todas.add(instruccion);
            todas.addAll(aplanar(instruccion));
        }
        return todas;
    }

    /**
     * Agrega a la lista los hijos de un bloque, recursivamente.
     *
     * @param instruccion bloque del que se bajan los hijos
     * @return lista plana de los descendientes
     */
    private static List<Instruccion> aplanar(Instruccion instruccion) {
        List<Instruccion> todas = new ArrayList<>();
        for (Instruccion hijo : instruccion.hijos()) {
            todas.add(hijo);
            todas.addAll(aplanar(hijo));
        }
        return todas;
    }
}
