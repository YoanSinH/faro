package com.faro.motor;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;
import com.faro.modelo.TipoCelda;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Todo lo que cambia mientras se ejecuta un programa: donde esta el farero, hacia donde mira,
 * cuanta energia le queda y que faros estan encendidos. Las instrucciones modifican este objeto.
 */
public final class Contexto {

    private final Tablero tablero;
    private final int energiaInicial;
    private final Set<Posicion> encendidos = new LinkedHashSet<>();

    private Posicion posicion;
    private Direccion direccion;
    private int energiaRestante;
    private int instruccionesEjecutadas;
    private boolean choque;

    public Contexto(Tablero tablero, Posicion inicio, Direccion direccion, int energia) {
        this.tablero = tablero;
        this.posicion = inicio;
        this.direccion = direccion;
        this.energiaInicial = energia;
        this.energiaRestante = energia;
    }

    /** Mueve el farero una celda. Si no puede, marca el choque y no gasta energia. */
    public boolean avanzar() {
        Posicion destino = posicion.mas(direccion);
        if (!tablero.transitable(destino)) {
            choque = true;
            return false;
        }
        posicion = destino;
        energiaRestante--;
        return true;
    }

    public void girar(Direccion nueva) {
        direccion = nueva;
    }

    /** Enciende el faro de la celda de enfrente. Devuelve false si no habia un faro apagado. */
    public boolean encender() {
        Posicion adelante = celdaAdelante();
        if (tablero.esFaro(adelante) && !encendidos.contains(adelante)) {
            encendidos.add(adelante);
            return true;
        }
        return false;
    }

    public void registrarInstruccion() {
        instruccionesEjecutadas++;
    }

    public void limpiarChoque() {
        choque = false;
    }

    public Posicion celdaAdelante() {
        return posicion.mas(direccion);
    }

    public boolean obstaculoAdelante() {
        return !tablero.transitable(celdaAdelante());
    }

    public boolean faroApagadoAdelante() {
        Posicion adelante = celdaAdelante();
        return tablero.esFaro(adelante) && !encendidos.contains(adelante);
    }

    public boolean bateriaBaja() {
        return energiaRestante * 4 < energiaInicial;
    }

    public boolean todosLosFarosEncendidos() {
        return encendidos.size() == tablero.faros().size();
    }

    public Tablero tablero() {
        return tablero;
    }

    public Posicion posicion() {
        return posicion;
    }

    public Direccion direccion() {
        return direccion;
    }

    public int energiaRestante() {
        return energiaRestante;
    }

    public int energiaInicial() {
        return energiaInicial;
    }

    public int energiaUsada() {
        return energiaInicial - energiaRestante;
    }

    public int instruccionesEjecutadas() {
        return instruccionesEjecutadas;
    }

    public Set<Posicion> farosEncendidos() {
        return Collections.unmodifiableSet(encendidos);
    }

    public int farosEncendidosTotal() {
        return encendidos.size();
    }

    public boolean huboChoque() {
        return choque;
    }

    public TipoCelda tipoActual() {
        return tablero.tipo(posicion);
    }
}
