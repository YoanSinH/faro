package com.faro.modelo;

/**
 * Un nivel completo: el tablero, la posicion inicial, los dos presupuestos y el objetivo.
 *
 * <p>Es el contrato entre los datos y el motor. Se construye desde JSON y valida en su propio
 * constructor las reglas del formato, de modo que un nivel incoherente no llega a jugarse.</p>
 *
 * @param id                 numero de nivel, de 1 en adelante
 * @param nombre             nombre visible en el menu y en el historial
 * @param descripcion        una linea que explica que se aprende en el nivel
 * @param tablero            escenario del nivel
 * @param direccionInicial   orientacion del farero al arrancar
 * @param energia            presupuesto de movimiento, en celdas
 * @param bloques            presupuesto de bloques del programa
 * @param optimo             menor cantidad de bloques conocida que resuelve el nivel
 * @param objetivo           condicion de victoria
 */
public record Nivel(int id,
                    String nombre,
                    String descripcion,
                    Tablero tablero,
                    Direccion direccionInicial,
                    int energia,
                    int bloques,
                    int optimo,
                    Objetivo objetivo) {

    /**
     * Valida la coherencia del nivel.
     *
     * <p>Comprueba que los identificadores sean positivos, que el optimo entre en el presupuesto
     * de bloques y que el objetivo pida exactamente los faros que hay en el mapa. Las tres
     * condiciones son las que mas errores producen al escribir un nivel a mano.</p>
     *
     * @throws IllegalArgumentException si alguna de las condiciones no se cumple
     */
    public Nivel {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del nivel debe ser positivo");
        }
        if (energia <= 0) {
            throw new IllegalArgumentException("La energia debe ser positiva");
        }
        if (bloques <= 0) {
            throw new IllegalArgumentException("El presupuesto de bloques debe ser positivo");
        }
        if (optimo <= 0 || optimo > bloques) {
            throw new IllegalArgumentException("El optimo debe estar entre 1 y el presupuesto de bloques");
        }
        if (objetivo.faros() != tablero.faros().size()) {
            throw new IllegalArgumentException("El objetivo pide " + objetivo.faros()
                    + " faros y el mapa tiene " + tablero.faros().size());
        }
    }

    /**
     * Devuelve la celda donde arranca el farero.
     *
     * <p>Es un atajo de {@code tablero.inicio()} que evita encadenar dos llamadas en el motor.</p>
     *
     * @return la posicion inicial del farero
     */
    public Posicion inicio() {
        return tablero.inicio();
    }

    /**
     * Construye un nivel sin descripcion, pensado para las pruebas y los prototipos.
     *
     * @param id               numero del nivel
     * @param nombre           nombre del nivel
     * @param tablero          escenario
     * @param direccionInicial orientacion inicial del farero
     * @param energia          presupuesto de movimiento
     * @param bloques          presupuesto de bloques
     * @param optimo           menor cantidad de bloques conocida
     * @param objetivo         condicion de victoria
     */
    public Nivel(int id, String nombre, Tablero tablero, Direccion direccionInicial,
                 int energia, int bloques, int optimo, Objetivo objetivo) {
        this(id, nombre, "", tablero, direccionInicial, energia, bloques, optimo, objetivo);
    }
}
