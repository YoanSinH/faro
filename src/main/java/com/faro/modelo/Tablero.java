package com.faro.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * El escenario de un nivel: una grilla de celdas con una base y uno o mas faros.
 * Es inmutable: no cambia durante la partida. Lo que cambia (posicion, energia, faros
 * encendidos) vive en el {@link com.faro.motor.Contexto}.
 */
public final class Tablero {

    private final int filas;
    private final int columnas;
    private final TipoCelda[][] celdas;
    private final Set<Posicion> faros;
    private final Posicion base;
    private final Posicion inicio;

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
     * 'B' es la base, 'F' un faro, '@' la posicion inicial del farero (opcional; si falta,
     * arranca en la base). Sin '@' ni 'B' el nivel es invalido.
     */
    public static Tablero desde(List<String> mapa) {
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

    public int filas() {
        return filas;
    }

    public int columnas() {
        return columnas;
    }

    public boolean dentro(Posicion p) {
        return p.fila() >= 0 && p.fila() < filas && p.columna() >= 0 && p.columna() < columnas;
    }

    public TipoCelda tipo(Posicion p) {
        if (!dentro(p)) {
            return TipoCelda.AGUA;
        }
        return celdas[p.fila()][p.columna()];
    }

    public boolean transitable(Posicion p) {
        return dentro(p) && tipo(p).transitable();
    }

    public boolean esFaro(Posicion p) {
        return dentro(p) && tipo(p) == TipoCelda.FARO;
    }

    public Set<Posicion> faros() {
        return faros;
    }

    public Posicion base() {
        return base;
    }

    public Posicion inicio() {
        return inicio;
    }

    /** Dibuja el tablero en texto plano, con el farero y los faros encendidos superpuestos. */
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
