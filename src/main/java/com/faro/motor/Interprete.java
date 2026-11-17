package com.faro.motor;

import com.faro.modelo.Nivel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * El interprete del lenguaje Luz.
 *
 * Recorre el programa con una pila explicita de marcos, de modo que puede ejecutar de a una
 * instruccion atomica por llamada a {@link #paso()}. Eso es lo que necesita la interfaz grafica
 * para animar la ejecucion y resaltar el bloque activo.
 */
public final class Interprete {

    private static final class Marco {
        private final List<Instruccion> cuerpo;
        private int indice;
        private int vueltas;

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

    public Interprete(Nivel nivel, Programa programa) {
        this.nivel = nivel;
        this.programa = programa;
        this.contexto = new Contexto(nivel.tablero(), nivel.inicio(),
                nivel.direccionInicial(), nivel.energia());
        if (!programa.estaVacio()) {
            pila.push(new Marco(programa.instrucciones(), 1));
        }
    }

    /** Ejecuta hasta la proxima instruccion atomica. Devuelve el estado despues del paso. */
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

    private void ejecutarAtomica(Instruccion instruccion) {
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

    private boolean exito() {
        if (!contexto.todosLosFarosEncendidos()) {
            return false;
        }
        return !nivel.objetivo().volverALaBase()
                || contexto.posicion().equals(nivel.tablero().base());
    }

    /** Ejecuta el programa completo de una vez. */
    public Resultado ejecutar() {
        while (estado == Estado.EN_CURSO) {
            paso();
        }
        return resultado();
    }

    public Resultado resultado() {
        return new Resultado(estado, contexto.instruccionesEjecutadas(), contexto.energiaUsada(),
                programa.bloques(), List.copyOf(eventos), contexto.farosEncendidosTotal());
    }

    public Estado estado() {
        return estado;
    }

    public Contexto contexto() {
        return contexto;
    }

    public Programa programa() {
        return programa;
    }

    public Nivel nivel() {
        return nivel;
    }

    public List<Evento> eventos() {
        return List.copyOf(eventos);
    }
}
