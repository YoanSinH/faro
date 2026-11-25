package com.faro.herramientas;

import com.faro.modelo.Direccion;
import com.faro.modelo.Nivel;
import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Busca la solucion mas corta de un nivel por busqueda en anchura.
 *
 * <p>Se usa para validar los niveles antes de publicarlos: si un nivel no tiene solucion dentro
 * de la energia disponible, la prueba falla y el nivel no sale. Tambien comprueba que el optimo
 * declarado sea realmente el minimo, porque la busqueda por anchura garantiza la primera
 * solucion encontrada es la de menos acciones.</p>
 */
public final class Solucionador {

    /** Las cuatro acciones posibles durante la busqueda. */
    public enum Accion {
        /** Girar 90 grados a la izquierda. */
        GIRAR_IZQ,
        /** Girar 90 grados a la derecha. */
        GIRAR_DER,
        /** Avanzar una celda. */
        AVANZAR,
        /** Encender el faro de enfrente. */
        ENCENDER
    }

    /**
     * Una solucion encontrada.
     *
     * @param acciones     acciones en orden de ejecucion
     * @param energiaUsada energia que consume la ruta
     */
    public record Solucion(List<Accion> acciones, int energiaUsada) {

        /**
         * Devuelve la cantidad de acciones de la solucion.
         *
         * @return el largo de la ruta
         */
        public int pasos() {
            return acciones.size();
        }
    }

    /**
     * Estado del mundo durante la busqueda: posicion, orientacion y faros encendidos.
     *
     * @param fila      fila del farero
     * @param columna   columna del farero
     * @param direccion orientacion
     * @param mascara   faros encendidos como mascara de bits
     */
    private record Estado(int fila, int columna, Direccion direccion, int mascara) {
    }

    /**
     * Nodo del arbol de busqueda, con puntero al padre para reconstruir el camino.
     *
     * @param estado  estado que representa
     * @param energia energia consumida hasta llegar
     * @param padre   nodo anterior
     * @param accion  accion que llevo hasta este nodo
     */
    private record Nodo(Estado estado, int energia, Nodo padre, Accion accion) {
    }

    private final Nivel nivel;
    private final Tablero tablero;
    private final List<Posicion> faros;
    private final int objetivoMascara;

    /**
     * Prepara la busqueda para un nivel.
     *
     * @param nivel nivel que se quiere resolver
     */
    public Solucionador(Nivel nivel) {
        this.nivel = nivel;
        this.tablero = nivel.tablero();
        this.faros = new ArrayList<>(tablero.faros());
        this.objetivoMascara = (1 << faros.size()) - 1;
    }

    /**
     * Busca la ruta mas corta que completa el nivel.
     *
     * <p>Explora en anchura y recuerda, para cada estado, la menor energia con la que se llego.
     * Un estado que se alcanza con menos energia puede volver a encolarse, porque deja mas
     * margen para el resto de la ruta.</p>
     *
     * @return la solucion, o vacio si el nivel no se puede completar con esa energia
     */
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

    /**
     * Aplica una accion a un nodo y devuelve el nodo resultante.
     *
     * @param nodo   nodo de partida
     * @param accion accion que se aplica
     * @return el nodo siguiente, o {@code null} si la accion no es posible
     */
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

    /**
     * Indica si un estado cumple el objetivo del nivel.
     *
     * @param estado estado a evaluar
     * @return {@code true} si estan todos los faros y, cuando corresponde, el farero esta en la base
     */
    private boolean esObjetivo(Estado estado) {
        if (estado.mascara != objetivoMascara) {
            return false;
        }
        return !nivel.objetivo().volverALaBase()
                || (estado.fila == tablero.base().fila() && estado.columna == tablero.base().columna());
    }

    /**
     * Reconstruye el camino desde la raiz hasta un nodo.
     *
     * @param nodo nodo final
     * @return las acciones en orden de ejecucion
     */
    private List<Accion> camino(Nodo nodo) {
        List<Accion> acciones = new ArrayList<>();
        for (Nodo actual = nodo; actual.padre != null; actual = actual.padre) {
            acciones.add(actual.accion);
        }
        java.util.Collections.reverse(acciones);
        return acciones;
    }
}
