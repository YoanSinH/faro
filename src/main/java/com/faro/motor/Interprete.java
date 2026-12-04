package com.faro.motor;

import com.faro.modelo.Nivel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * El interprete del lenguaje Luz.
 *
 * <p>Recorre el programa con una pila explicita de marcos, de modo que puede ejecutar de a una
 * instruccion atomica por llamada a {@link #paso()}. Eso es lo que necesita la interfaz
 * grafica para animar la ejecucion y resaltar el bloque activo, y tambien lo que permite
 * detenerse exactamente en el bloque que produjo el error.</p>
 *
 * <p>El interprete no conoce la interfaz ni el puntaje: solo ejecuta y describe.</p>
 */
public final class Interprete {

    /**
     * Un marco de ejecucion: un cuerpo de instrucciones con su posicion actual y las vueltas
     * que le quedan. Cambia de estado mientras se ejecuta, por eso no es un registro.
     */
    private static final class Marco {
        private final List<Instruccion> cuerpo;
        private int indice;
        private int vueltas;

        /**
         * Crea un marco para un cuerpo de instrucciones.
         *
         * @param cuerpo  instrucciones que se recorren
         * @param vueltas cantidad de veces que hay que recorrerlas
         */
        Marco(List<Instruccion> cuerpo, int vueltas) {
            this.cuerpo = cuerpo;
            this.vueltas = vueltas;
        }
    }

    private final Nivel nivel;
    private final Programa programa;
    private final Contexto contexto;
    private final Deque<Marco> pila = new ArrayDeque<>();
    private final List<Evento> eventos = new ArrayList<>();
    private Estado estado = Estado.EN_CURSO;
    private Instruccion actual;

    /**
     * Prepara la ejecucion de un programa sobre un nivel.
     *
     * <p>Crea el contexto inicial con la energia y la posicion del nivel, y apila el cuerpo del
     * programa. No ejecuta nada todavia: para eso esta {@link #paso()}.</p>
     *
     * @param nivel    nivel que se va a jugar
     * @param programa programa armado por el jugador
     */
    public Interprete(Nivel nivel, Programa programa) {
        this.nivel = nivel;
        this.programa = programa;
        this.contexto = new Contexto(nivel.tablero(), nivel.inicio(),
                nivel.direccionInicial(), nivel.energia());
        if (!programa.estaVacio()) {
            pila.push(new Marco(programa.instrucciones(), 1));
        }
    }

    /**
     * Ejecuta hasta la proxima instruccion atomica y devuelve el estado resultante.
     *
     * <p>Los bloques de control no cuentan como paso: se desarman y se apilan, y el metodo
     * sigue hasta encontrar una instruccion que modifique el mundo. Si el programa se termino,
     * decide entre exito e incompleto.</p>
     *
     * @return el estado de la ejecucion despues del paso
     */
    public Estado paso() {
        if (estado != Estado.EN_CURSO) {
            return estado;
        }
        while (true) {
            Marco marco = pila.peek();
            if (marco == null) {
                estado = exito() ? Estado.EXITO : Estado.PROGRAMA_INCOMPLETO;
                return estado;
            }
            if (marco.indice >= marco.cuerpo.size()) {
                marco.vueltas--;
                if (marco.vueltas > 0) {
                    marco.indice = 0;
                    continue;
                }
                pila.pop();
                continue;
            }

            Instruccion instruccion = marco.cuerpo.get(marco.indice++);

            switch (instruccion) {
                case Repetir repetir -> {
                    pila.push(new Marco(repetir.cuerpo(), repetir.veces()));
                    continue;
                }
                case Condicional condicional -> {
                    List<Instruccion> rama = condicional.sensor().evaluar(contexto)
                            ? condicional.entonces()
                            : condicional.siNo();
                    if (rama.isEmpty()) {
                        continue;
                    }
                    pila.push(new Marco(rama, 1));
                    continue;
                }
                case Avanzar avanzar -> ejecutarAtomica(avanzar);
                case Girar girar -> ejecutarAtomica(girar);
                case Encender encender -> ejecutarAtomica(encender);
            }
            return estado;
        }
    }

    /**
     * Ejecuta una instruccion atomica, la anota en la traza y actualiza el estado.
     *
     * @param instruccion bloque atomico que se ejecuta
     */
    private void ejecutarAtomica(Instruccion instruccion) {
        this.actual = instruccion;
        instruccion.ejecutar(contexto);
        contexto.registrarInstruccion();
        eventos.add(new Evento(eventos.size() + 1, instruccion.texto(), contexto.posicion(),
                contexto.direccion(), contexto.energiaRestante(), contexto.farosEncendidosTotal()));

        if (contexto.huboChoque()) {
            estado = Estado.CHOQUE;
        } else if (exito()) {
            estado = Estado.EXITO;
        } else if (contexto.energiaRestante() <= 0) {
            estado = Estado.SIN_ENERGIA;
        }
    }

    /**
     * Evalua la condicion de victoria del nivel.
     *
     * @return {@code true} si todos los faros estan encendidos y, cuando corresponde, el farero
     *         esta en la base
     */
    private boolean exito() {
        if (!contexto.todosLosFarosEncendidos()) {
            return false;
        }
        return !nivel.objetivo().volverALaBase()
                || contexto.posicion().equals(nivel.tablero().base());
    }

    /**
     * Ejecuta el programa completo de una vez.
     *
     * @return el resultado con la traza de todos los pasos
     */
    public Resultado ejecutar() {
        while (estado == Estado.EN_CURSO) {
            paso();
        }
        return resultado();
    }

    /**
     * Arma el resultado con lo ejecutado hasta el momento.
     *
     * @return el estado final, el gasto de energia, el tamano del programa y la traza
     */
    public Resultado resultado() {
        return new Resultado(estado, contexto.instruccionesEjecutadas(), contexto.energiaUsada(),
                programa.bloques(), List.copyOf(eventos), contexto.farosEncendidosTotal());
    }

    /**
     * Devuelve el estado actual de la ejecucion.
     *
     * @return el estado, que es {@link Estado#EN_CURSO} mientras no haya terminado
     */
    public Estado estado() {
        return estado;
    }

    /**
     * Devuelve el estado del mundo para que la vista lo dibuje.
     *
     * @return el contexto de la partida
     */
    public Contexto contexto() {
        return contexto;
    }

    /**
     * Devuelve el programa que se esta ejecutando.
     *
     * @return el programa del jugador
     */
    public Programa programa() {
        return programa;
    }

    /**
     * Devuelve el nivel que se esta jugando.
     *
     * @return el nivel en curso
     */
    public Nivel nivel() {
        return nivel;
    }

    /**
     * Devuelve el bloque atomico que se ejecuto en el ultimo paso.
     *
     * <p>La interfaz lo usa para resaltar la instruccion activa en el editor. Es el mismo objeto
     * que el jugador agrego al programa, asi que alcanza con compararlo por identidad.</p>
     *
     * @return la ultima instruccion ejecutada, o vacio si todavia no se ejecuto ninguna
     */
    public java.util.Optional<Instruccion> instruccionActual() {
        return java.util.Optional.ofNullable(actual);
    }

    /**
     * Devuelve la traza de pasos ejecutados hasta el momento.
     *
     * @return lista inmutable de eventos
     */
    public List<Evento> eventos() {
        return List.copyOf(eventos);
    }
}
