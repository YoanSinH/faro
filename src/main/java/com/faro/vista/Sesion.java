package com.faro.vista;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.faro.modelo.Nivel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Progreso y ranking guardados en disco.
 *
 * <p>El archivo vive en {@code ~/.faro/progreso.json} y se lee al arrancar. Guardar el progreso
 * fuera del proyecto permite recompilar sin perder las marcas y deja el repositorio limpio.</p>
 */
public final class Sesion {

    /** Datos guardados de un nivel ya jugado. */
    public static final class Marca {
        /** Estrellas conseguidas, de 0 a 3. */
        public int estrellas;
        /** Mejor puntaje conseguido. */
        public int mejorPuntaje;
        /** Menor cantidad de bloques con la que se gano. */
        public int bloques;

        /**
         * Constructor vacio que necesita Jackson.
         */
        public Marca() {
        }

        /**
         * Crea una marca con sus valores.
         *
         * @param estrellas    estrellas conseguidas
         * @param mejorPuntaje mejor puntaje
         * @param bloques      menor cantidad de bloques
         */
        public Marca(int estrellas, int mejorPuntaje, int bloques) {
            this.estrellas = estrellas;
            this.mejorPuntaje = mejorPuntaje;
            this.bloques = bloques;
        }
    }

    /** Una entrada del ranking de un nivel. */
    public static final class Registro {
        /** Nivel al que corresponde. */
        public int nivel;
        /** Iniciales de tres letras del jugador. */
        public String iniciales;
        /** Puntaje conseguido. */
        public int puntaje;
        /** Fecha de la partida, en formato ISO. */
        public String fecha;

        /**
         * Constructor vacio que necesita Jackson.
         */
        public Registro() {
        }

        /**
         * Crea un registro de ranking.
         *
         * @param nivel     nivel jugado
         * @param iniciales iniciales del jugador
         * @param puntaje   puntaje conseguido
         * @param fecha     fecha de la partida
         */
        public Registro(int nivel, String iniciales, int puntaje, String fecha) {
            this.nivel = nivel;
            this.iniciales = iniciales;
            this.puntaje = puntaje;
            this.fecha = fecha;
        }
    }

    /** Estructura del archivo JSON. */
    public static final class Datos {
        /** Marcas por numero de nivel. */
        public Map<String, Marca> marcas = new HashMap<>();
        /** Entradas de ranking, en cualquier orden. */
        public List<Registro> ranking = new ArrayList<>();
    }

    private static final Path ARCHIVO = Path.of(System.getProperty("faro.progreso",
            Path.of(System.getProperty("user.home"), ".faro", "progreso.json").toString()));

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final Datos datos;

    /**
     * Crea una sesion a partir de los datos ya leidos.
     *
     * @param datos progreso y ranking en memoria
     */
    private Sesion(Datos datos) {
        this.datos = datos;
    }

    /**
     * Lee el progreso guardado; si no existe o esta roto, empieza de cero.
     *
     * @return la sesion lista para usar
     */
    public static Sesion cargar() {
        try {
            if (Files.exists(ARCHIVO)) {
                return new Sesion(new ObjectMapper().readValue(ARCHIVO.toFile(), Datos.class));
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer el progreso: " + e.getMessage());
        }
        return new Sesion(new Datos());
    }

    /**
     * Guarda el progreso en disco.
     */
    public void guardar() {
        try {
            Files.createDirectories(ARCHIVO.getParent());
            mapper.writeValue(ARCHIVO.toFile(), datos);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el progreso: " + e.getMessage());
        }
    }

    /**
     * Devuelve las estrellas conseguidas en un nivel.
     *
     * @param nivel numero de nivel
     * @return de 0 a 3
     */
    public int estrellas(int nivel) {
        Marca marca = datos.marcas.get(String.valueOf(nivel));
        return marca == null ? 0 : marca.estrellas;
    }

    /**
     * Devuelve la marca de un nivel, si existe.
     *
     * @param nivel numero de nivel
     * @return la marca o {@code null}
     */
    public Marca marca(int nivel) {
        return datos.marcas.get(String.valueOf(nivel));
    }

    /**
     * Registra el resultado de una partida ganada.
     *
     * <p>Solo reemplaza la marca anterior si el resultado es mejor, de modo que volver a jugar
     * nunca empeora el historial.</p>
     *
     * @param nivel     nivel jugado
     * @param estrellas estrellas conseguidas
     * @param puntaje   puntaje conseguido
     * @param bloques   bloques que uso el programa
     */
    public void registrar(int nivel, int estrellas, int puntaje, int bloques) {
        Marca actual = datos.marcas.get(String.valueOf(nivel));
        if (actual == null || puntaje > actual.mejorPuntaje
                || estrellas > actual.estrellas
                || bloques < actual.bloques) {
            int mejores = actual == null ? puntaje : Math.max(actual.mejorPuntaje, puntaje);
            int mejorEstrella = actual == null ? estrellas : Math.max(actual.estrellas, estrellas);
            int menosBloques = actual == null ? bloques : Math.min(actual.bloques, bloques);
            datos.marcas.put(String.valueOf(nivel), new Marca(mejorEstrella, mejores, menosBloques));
        }
        guardar();
    }

    /**
     * Agrega una entrada al ranking de un nivel.
     *
     * @param nivel     nivel jugado
     * @param iniciales iniciales del jugador
     * @param puntaje   puntaje conseguido
     */
    public void anotarRanking(int nivel, String iniciales, int puntaje) {
        String quien = (iniciales == null || iniciales.isBlank() ? "AAA" : iniciales.trim().toUpperCase());
        if (quien.length() > 3) {
            quien = quien.substring(0, 3);
        }
        datos.ranking.add(new Registro(nivel, quien, puntaje, LocalDate.now().toString()));
        guardar();
    }

    /**
     * Devuelve las mejores marcas de un nivel.
     *
     * @param nivel numero de nivel
     * @return hasta diez entradas ordenadas de mayor a menor puntaje
     */
    public List<Registro> ranking(int nivel) {
        return datos.ranking.stream()
                .filter(r -> r.nivel == nivel)
                .sorted(Comparator.comparingInt((Registro r) -> r.puntaje).reversed())
                .limit(10)
                .toList();
    }

    /**
     * Cuenta cuantos niveles tienen al menos una estrella.
     *
     * @param niveles niveles del juego
     * @return la cantidad de niveles completados
     */
    public int nivelesCompletados(List<Nivel> niveles) {
        return (int) niveles.stream().filter(n -> estrellas(n.id()) > 0).count();
    }
}
