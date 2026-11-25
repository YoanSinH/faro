package com.faro.modelo;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * El escenario de un nivel: una grilla de celdas con una base y uno o mas faros.
 *
 * <p>Es inmutable: no cambia durante la partida. Lo que cambia (posicion, energia y faros
 * encendidos) vive en {@link com.faro.motor.Contexto}. Esa separacion permite reiniciar un
 * nivel sin volver a leer el archivo y garantiza que una ejecucion no altere el escenario.</p>
 */
public final class Tablero {

    private final int filas;
    private final int columnas;
    private final TipoCelda[][] celdas;
    private final Set<Posicion> faros;
    private final Posicion base;
    private final Posicion inicio;

    /**
     * Construye un tablero ya validado. Es privado a proposito: la unica forma de crear uno es
     * {@link #desde(java.util.List)}, que es quien aplica las reglas del formato.
     *
     * @param filas    cantidad de filas
     * @param columnas cantidad de columnas
     * @param celdas   matriz de tipos de celda
     * @param faros    posiciones de los faros
     * @param base     posicion de la base
     * @param inicio   posicion inicial del farero
     */
    private Tablero(int filas, int columnas, TipoCelda[][] celdas, Set<Posicion> faros,
                    Posicion base, Posicion inicio) {
        this.filas = filas;
        this.columnas = columnas;
        this.celdas = celdas;
        this.faros = Collections.unmodifiableSet(faros);
        this.base = base;
        this.inicio = inicio;
    }

    /**
     * Construye el tablero a partir del mapa del nivel.
     *
     * <p>Cada caracter del mapa representa una celda: el punto es tierra, la tilde agua, el
     * numeral roca, la letra {@code B} la base, la letra {@code F} un faro y la arroba la
     * posicion inicial del farero. La arroba es opcional: si no aparece, el farero arranca en
     * la base. La base tambien es opcional si hay arroba, y en ese caso el inicio hace de base.</p>
     *
     * @param mapa filas del nivel, de arriba abajo
     * @return el tablero listo para jugar
     * @throws IllegalArgumentException si el mapa esta vacio, tiene filas de distinto largo,
     *                                  tiene mas de una base, mas de una arroba o no define
     *                                  ni base ni posicion inicial
     */
    public static Tablero desde(java.util.List<String> mapa) {
        if (mapa == null || mapa.isEmpty()) {
            throw new IllegalArgumentException("El mapa esta vacio");
        }
        int filas = mapa.size();
        int columnas = mapa.get(0).length();
        TipoCelda[][] celdas = new TipoCelda[filas][columnas];
        Set<Posicion> faros = new LinkedHashSet<>();
        Posicion base = null;
        Posicion inicio = null;

        for (int f = 0; f < filas; f++) {
            String fila = mapa.get(f);
            if (fila.length() != columnas) {
                throw new IllegalArgumentException(
                        "La fila " + f + " mide " + fila.length() + " y se esperaban " + columnas);
            }
            for (int c = 0; c < columnas; c++) {
                char simbolo = fila.charAt(c);
                Posicion posicion = new Posicion(f, c);
                if (simbolo == '@') {
                    if (inicio != null) {
                        throw new IllegalArgumentException("El mapa tiene mas de un '@'");
                    }
                    inicio = posicion;
                }
                if (simbolo == 'B') {
                    if (base != null) {
                        throw new IllegalArgumentException("El mapa tiene mas de una base");
                    }
                    base = posicion;
                }
                celdas[f][c] = TipoCelda.desdeSimbolo(simbolo);
                if (celdas[f][c] == TipoCelda.FARO) {
                    faros.add(posicion);
                }
            }
        }
        if (base == null && inicio == null) {
            throw new IllegalArgumentException("El mapa necesita una base ('B') o un inicio ('@')");
        }
        if (base == null) {
            base = inicio;
            celdas[base.fila()][base.columna()] = TipoCelda.BASE;
        }
        if (inicio == null) {
            inicio = base;
        }
        return new Tablero(filas, columnas, celdas, faros, base, inicio);
    }

    /**
     * Devuelve la cantidad de filas del tablero.
     *
     * @return el alto en celdas
     */
    public int filas() {
        return filas;
    }

    /**
     * Devuelve la cantidad de columnas del tablero.
     *
     * @return el ancho en celdas
     */
    public int columnas() {
        return columnas;
    }

    /**
     * Indica si una posicion cae dentro del tablero.
     *
     * @param p posicion a comprobar
     * @return {@code true} si la fila y la columna estan dentro de los limites
     */
    public boolean dentro(Posicion p) {
        return p.fila() >= 0 && p.fila() < filas && p.columna() >= 0 && p.columna() < columnas;
    }

    /**
     * Devuelve el tipo de celda de una posicion.
     *
     * <p>Fuera del tablero devuelve agua, de modo que quien pregunte por el borde reciba una
     * respuesta coherente con la regla de que no se puede salir.</p>
     *
     * @param p posicion consultada
     * @return el tipo de celda, o {@link TipoCelda#AGUA} si esta fuera
     */
    public TipoCelda tipo(Posicion p) {
        if (!dentro(p)) {
            return TipoCelda.AGUA;
        }
        return celdas[p.fila()][p.columna()];
    }

    /**
     * Indica si el farero puede entrar en una posicion.
     *
     * @param p posicion consultada
     * @return {@code true} si la celda existe y es transitable
     */
    public boolean transitable(Posicion p) {
        return dentro(p) && tipo(p).transitable();
    }

    /**
     * Indica si una posicion tiene un faro.
     *
     * @param p posicion consultada
     * @return {@code true} si hay un faro en esa celda
     */
    public boolean esFaro(Posicion p) {
        return dentro(p) && tipo(p) == TipoCelda.FARO;
    }

    /**
     * Devuelve las posiciones de todos los faros del nivel.
     *
     * @return conjunto inmutable de posiciones
     */
    public Set<Posicion> faros() {
        return faros;
    }

    /**
     * Devuelve la posicion de la base, que es el destino obligatorio del regreso.
     *
     * @return la posicion de la base
     */
    public Posicion base() {
        return base;
    }

    /**
     * Devuelve la posicion donde arranca el farero.
     *
     * @return la posicion inicial
     */
    public Posicion inicio() {
        return inicio;
    }

    /**
     * Dibuja el tablero en texto plano para la consola.
     *
     * <p>Superpone al farero como una flecha segun su orientacion y marca con asterisco los
     * faros ya encendidos. Es la unica representacion del tablero fuera de las pruebas: la
     * interfaz grafica dibuja su propia version.</p>
     *
     * @param encendidos  faros encendidos en este momento
     * @param farero      posicion actual del farero
     * @param direccion   orientacion actual del farero
     * @return el tablero dibujado, listo para imprimir
     */
    public String dibujar(Set<Posicion> encendidos, Posicion farero, Direccion direccion) {
        char flecha = switch (direccion) {
            case N -> '^';
            case E -> '>';
            case S -> 'v';
            case O -> '<';
        };
        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 0; c < columnas; c++) {
            sb.append(c % 10);
        }
        sb.append(System.lineSeparator());
        for (int f = 0; f < filas; f++) {
            sb.append(String.format("%2d ", f));
            for (int c = 0; c < columnas; c++) {
                Posicion p = new Posicion(f, c);
                if (p.equals(farero)) {
                    sb.append(flecha);
                } else if (encendidos.contains(p)) {
                    sb.append('*');
                } else {
                    sb.append(celdas[f][c].simbolo());
                }
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }
}
