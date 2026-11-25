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
 * cuanta energia le queda y que faros estan encendidos.
 *
 * <p>Las instrucciones modifican este objeto; el {@link Tablero}, en cambio, es inmutable. La
 * separacion permite reiniciar una partida creando un contexto nuevo sobre el mismo nivel.</p>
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

    /**
     * Crea el estado inicial de una partida.
     *
     * @param tablero   escenario del nivel
     * @param inicio    posicion donde arranca el farero
     * @param direccion orientacion inicial
     * @param energia   energia disponible al empezar
     */
    public Contexto(Tablero tablero, Posicion inicio, Direccion direccion, int energia) {
        this.tablero = tablero;
        this.posicion = inicio;
        this.direccion = direccion;
        this.energiaInicial = energia;
        this.energiaRestante = energia;
    }

    /**
     * Mueve al farero una celda en la direccion actual.
     *
     * <p>Si el destino no es transitable no se mueve, no gasta energia y deja marcado el
     * choque, para que el interprete pueda cortar la ejecucion en ese bloque.</p>
     *
     * @return {@code true} si el movimiento se realizo
     */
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

    /**
     * Cambia la orientacion del farero.
     *
     * @param nueva direccion hacia la que pasa a mirar
     */
    public void girar(Direccion nueva) {
        direccion = nueva;
    }

    /**
     * Enciende el faro de la celda de enfrente.
     *
     * <p>Solo funciona si hay un faro y todavia esta apagado; encender dos veces el mismo faro
     * no es un error, simplemente no hace nada.</p>
     *
     * @return {@code true} si efectivamente encendio un faro
     */
    public boolean encender() {
        Posicion adelante = celdaAdelante();
        if (tablero.esFaro(adelante) && !encendidos.contains(adelante)) {
            encendidos.add(adelante);
            return true;
        }
        return false;
    }

    /**
     * Anota que se ejecuto una instruccion atomica.
     *
     * <p>El conteo incluye la instruccion que produjo el choque, porque tambien fue leida y
     * ejecutada desde el punto de vista del programa.</p>
     */
    public void registrarInstruccion() {
        instruccionesEjecutadas++;
    }

    /**
     * Borra la marca de choque para reutilizar el contexto en otra ejecucion.
     */
    public void limpiarChoque() {
        choque = false;
    }

    /**
     * Devuelve la celda que tiene el farero justo enfrente.
     *
     * @return la posicion de adelante, aunque quede fuera del tablero
     */
    public Posicion celdaAdelante() {
        return posicion.mas(direccion);
    }

    /**
     * Indica si la celda de enfrente bloquea el paso.
     *
     * @return {@code true} si el farero no podria avanzar
     */
    public boolean obstaculoAdelante() {
        return !tablero.transitable(celdaAdelante());
    }

    /**
     * Indica si hay un faro apagado justo enfrente.
     *
     * @return {@code true} si encender tendria efecto
     */
    public boolean faroApagadoAdelante() {
        Posicion adelante = celdaAdelante();
        return tablero.esFaro(adelante) && !encendidos.contains(adelante);
    }

    /**
     * Indica si queda menos de un cuarto de la energia inicial.
     *
     * <p>Es la condicion del sensor de bateria baja y, a la vez, el aviso que el juego usa para
     * sugerir que conviene volver.</p>
     *
     * @return {@code true} si la energia esta por debajo del 25 por ciento
     */
    public boolean bateriaBaja() {
        return energiaRestante * 4 < energiaInicial;
    }

    /**
     * Indica si ya se encendieron todos los faros del nivel.
     *
     * @return {@code true} si no queda ningun faro apagado
     */
    public boolean todosLosFarosEncendidos() {
        return encendidos.size() == tablero.faros().size();
    }

    /**
     * Devuelve el tablero sobre el que se juega.
     *
     * @return el escenario del nivel
     */
    public Tablero tablero() {
        return tablero;
    }

    /**
     * Devuelve la posicion actual del farero.
     *
     * @return la celda que ocupa
     */
    public Posicion posicion() {
        return posicion;
    }

    /**
     * Devuelve la orientacion actual del farero.
     *
     * @return la direccion hacia la que mira
     */
    public Direccion direccion() {
        return direccion;
    }

    /**
     * Devuelve la energia que queda.
     *
     * @return los puntos de energia disponibles
     */
    public int energiaRestante() {
        return energiaRestante;
    }

    /**
     * Devuelve la energia con la que arranco el nivel.
     *
     * @return el presupuesto inicial de movimiento
     */
    public int energiaInicial() {
        return energiaInicial;
    }

    /**
     * Devuelve la energia consumida hasta el momento.
     *
     * @return la diferencia entre la energia inicial y la restante
     */
    public int energiaUsada() {
        return energiaInicial - energiaRestante;
    }

    /**
     * Devuelve cuantas instrucciones atomicas se ejecutaron.
     *
     * @return el conteo de pasos
     */
    public int instruccionesEjecutadas() {
        return instruccionesEjecutadas;
    }

    /**
     * Devuelve las posiciones de los faros encendidos.
     *
     * @return conjunto inmutable de posiciones
     */
    public Set<Posicion> farosEncendidos() {
        return Collections.unmodifiableSet(encendidos);
    }

    /**
     * Devuelve cuantos faros se encendieron.
     *
     * @return la cantidad de faros encendidos
     */
    public int farosEncendidosTotal() {
        return encendidos.size();
    }

    /**
     * Indica si la ultima instruccion produjo un choque.
     *
     * @return {@code true} si el farero intento entrar en una celda bloqueada
     */
    public boolean huboChoque() {
        return choque;
    }

    /**
     * Devuelve el tipo de celda que ocupa el farero.
     *
     * @return el tipo de la celda actual
     */
    public TipoCelda tipoActual() {
        return tablero.tipo(posicion);
    }
}
