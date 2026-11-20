package com.faro.herramientas;

import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Busca la solucion mas corta de un nivel (cantidad de acciones) por busqueda en anchura.
 *
 * Se usa para validar los niveles antes de publicarlos: si un nivel no tiene solucion dentro de
 * la energia disponible, la prueba falla y el nivel no sale.
 */
public final class Solucionador {

    public enum Accion { GIRAR_IZQ, GIRAR_DER, AVANZAR, ENCENDER }

    public record Solucion(List<Accion> acciones, int energiaUsada) {
        public int pasos() {
            return acciones.size();
        }
    }

    private record Estado(int fila, int columna, Direccion direccion, int mascara) {
    }

    private record Nodo(Estado estado, int energia, Nodo padre, Accion accion) {
    }

    private final Nivel nivel;
    private final Tablero tablero;
    private final List<Posicion> faros;
    private final int objetivoMascara;

    public Solucionador(Nivel nivel) {
        this.nivel = nivel;
        this.tablero = nivel.tablero();
        this.faros = new ArrayList<>(tablero.faros());
        this.objetivoMascara = (1 << faros.size()) - 1;
    }

    public Optional<Solucion> resolver() {
        Estado inicial = new Estado(nivel.inicio().fila(), nivel.inicio().columna(),
                nivel.direccionInicial(), 0);
        Map<Estado, Integer> mejorEnergia = new HashMap<>();
        Deque<Nodo> cola = new ArrayDeque<>();

        Nodo raiz = new Nodo(inicial, 0, null, null);
        cola.add(raiz);
        mejorEnergia.put(inicial, 0);

        while (!cola.isEmpty()) {
            Nodo nodo = cola.poll();
            if (esObjetivo(nodo.estado)) {
                return Optional.of(new Solucion(camino(nodo), nodo.energia));
            }
            for (Accion accion : Accion.values()) {
                Nodo siguiente = aplicar(nodo, accion);
                if (siguiente == null) {
                    continue;
                }
                Integer previa = mejorEnergia.get(siguiente.estado);
                if (previa != null && previa <= siguiente.energia) {
                    continue;
                }
                mejorEnergia.put(siguiente.estado, siguiente.energia);
                cola.add(siguiente);
            }
        }
        return Optional.empty();
    }

    private Nodo aplicar(Nodo nodo, Accion accion) {
        Estado e = nodo.estado;
        Posicion posicion = new Posicion(e.fila, e.columna);
        return switch (accion) {
            case GIRAR_IZQ -> new Nodo(new Estado(e.fila, e.columna, e.direccion.izquierda(), e.mascara),
                    nodo.energia, nodo, accion);
            case GIRAR_DER -> new Nodo(new Estado(e.fila, e.columna, e.direccion.derecha(), e.mascara),
                    nodo.energia, nodo, accion);
            case AVANZAR -> {
                Posicion destino = posicion.mas(e.direccion);
                int energia = nodo.energia + 1;
                if (!tablero.transitable(destino) || energia > nivel.energia()) {
                    yield null;
                }
                yield new Nodo(new Estado(destino.fila(), destino.columna(), e.direccion, e.mascara),
                        energia, nodo, accion);
            }
            case ENCENDER -> {
                Posicion adelante = posicion.mas(e.direccion);
                int indice = faros.indexOf(adelante);
                int mascara = e.mascara;
                if (indice >= 0 && (mascara & (1 << indice)) == 0) {
                    mascara |= (1 << indice);
                }
                yield new Nodo(new Estado(e.fila, e.columna, e.direccion, mascara), nodo.energia, nodo, accion);
            }
        };
    }

    private boolean esObjetivo(Estado estado) {
        if (estado.mascara != objetivoMascara) {
            return false;
        }
        return !nivel.objetivo().volverALaBase()
                || (estado.fila == tablero.base().fila() && estado.columna == tablero.base().columna());
    }

    private List<Accion> camino(Nodo nodo) {
        List<Accion> acciones = new ArrayList<>();
        for (Nodo actual = nodo; actual.padre != null; actual = actual.padre) {
            acciones.add(actual.accion);
        }
        java.util.Collections.reverse(acciones);
        return acciones;
    }
}
