package com.faro;

import com.faro.herramientas.Programas;
import com.faro.herramientas.Solucionador;
import com.faro.io.LectorNiveles;
import com.faro.motor.Estado;
import com.faro.motor.Interprete;
import com.faro.motor.Resultado;
import com.faro.modelo.Nivel;
import com.faro.puntaje.Puntaje;

import java.util.List;
import java.util.Optional;

/**
 * La cara visible de la Entrega 2: una consola que lista los niveles, los dibuja, los resuelve
 * y verifica que todos tengan solucion.
 *
 * <p>La interfaz JavaFX llega en la Entrega 3, pero el motor ya expone todo lo que la vista
 * necesita: un interprete que avanza de a un paso y un contexto que dice donde esta cada cosa.</p>
 */
public final class App {

    /**
     * Clase de arranque: no se instancia.
     */
    private App() {
    }

    /**
     * Punto de entrada de la consola.
     *
     * <p>Acepta un comando como primer argumento: {@code listar}, {@code mostrar}, {@code
     * resolver} o {@code verificar}. Sin argumentos muestra la ayuda.</p>
     *
     * @param args comando y, cuando hace falta, el numero de nivel
     */
    public static void main(String[] args) {
        LectorNiveles lector = new LectorNiveles();
        List<Nivel> niveles = lector.cargarTodos();
        String comando = args.length == 0 ? "ayuda" : args[0].toLowerCase();

        switch (comando) {
            case "listar" -> listar(niveles);
            case "mostrar" -> mostrar(niveles, args);
            case "resolver" -> resolver(niveles, args);
            case "verificar" -> verificar(niveles);
            default -> ayuda();
        }
    }

    /**
     * Imprime la ayuda de la consola.
     */
    private static void ayuda() {
        System.out.println("""
                FARO - motor del juego (Entrega 2)

                  listar            muestra los seis niveles
                  mostrar <id>      dibuja el tablero de un nivel
                  resolver <id>     busca la solucion mas corta y la ejecuta
                  verificar         resuelve y verifica los seis niveles

                Ejemplo:  mvn -q exec:java -Dexec.args="verificar"
                """);
    }

    /**
     * Imprime una tabla con todos los niveles.
     *
     * @param niveles niveles cargados
     */
    private static void listar(List<Nivel> niveles) {
        System.out.printf("%-3s %-18s %-6s %-6s %-8s %-8s %-6s%n",
                "ID", "NIVEL", "TABLERO", "FAROS", "ENERGIA", "BLOQUES", "OPTIMO");
        System.out.println("-".repeat(62));
        for (Nivel n : niveles) {
            System.out.printf("%-3d %-18s %-7s %-6d %-8d %-8d %-6d%n",
                    n.id(), n.nombre(),
                    n.tablero().filas() + "x" + n.tablero().columnas(),
                    n.tablero().faros().size(), n.energia(), n.bloques(), n.optimo());
        }
    }

    /**
     * Dibuja el tablero inicial de un nivel y sus datos.
     *
     * @param niveles niveles cargados
     * @param args    argumentos de la consola, con el numero de nivel en la segunda posicion
     */
    private static void mostrar(List<Nivel> niveles, String[] args) {
        Nivel nivel = buscar(niveles, args);
        System.out.println();
        System.out.println("Nivel " + nivel.id() + " - " + nivel.nombre());
        if (!nivel.descripcion().isBlank()) {
            System.out.println(nivel.descripcion());
        }
        System.out.println();
        System.out.print(nivel.tablero().dibujar(java.util.Set.of(), nivel.inicio(),
                nivel.direccionInicial()));
        System.out.println();
        int faros = nivel.objetivo().faros();
        System.out.println("Objetivo: encender " + faros + (faros == 1 ? " faro" : " faros")
                + (nivel.objetivo().volverALaBase() ? " y volver a la base" : ""));
        System.out.println("Energia: " + nivel.energia() + "   Bloques: " + nivel.bloques()
                + "   Optimo: " + nivel.optimo());
        System.out.println();
        System.out.println("Leyenda: B base  F faro  # roca  ~ agua  . tierra");
    }

    /**
     * Busca la solucion mas corta de un nivel y la ejecuta para comprobar que gana.
     *
     * @param niveles niveles cargados
     * @param args    argumentos de la consola, con el numero de nivel en la segunda posicion
     */
    private static void resolver(List<Nivel> niveles, String[] args) {
        Nivel nivel = buscar(niveles, args);
        Solucionador solucionador = new Solucionador(nivel);
        Optional<Solucionador.Solucion> solucion = solucionador.resolver();

        System.out.println();
        System.out.println("Nivel " + nivel.id() + " - " + nivel.nombre());
        if (solucion.isEmpty()) {
            System.out.println("SIN SOLUCION con la energia disponible.");
            return;
        }
        Solucionador.Solucion s = solucion.get();
        System.out.println("Solucion mas corta: " + s.pasos() + " acciones, "
                + s.energiaUsada() + " de " + nivel.energia() + " de energia.");
        System.out.println();
        for (int i = 0; i < s.acciones().size(); i++) {
            System.out.printf("%2d. %s%n", i + 1, nombreDe(s.acciones().get(i)));
        }

        Resultado resultado = new Interprete(nivel, Programas.desdeAcciones(s.acciones())).ejecutar();
        System.out.println();
        System.out.println("Ejecucion: " + resultado.estado().descripcion()
                + " en " + resultado.pasos() + " pasos.");
    }

    /**
     * Resuelve y ejecuta los seis niveles, e informa si alguno tiene problemas.
     *
     * @param niveles niveles cargados
     */
    private static void verificar(List<Nivel> niveles) {
        System.out.println();
        System.out.printf("%-3s %-18s %-10s %-10s %-8s %s%n",
                "ID", "NIVEL", "ACCIONES", "BLOQUES", "ENERGIA", "RESULTADO");
        System.out.println("-".repeat(72));
        int fallas = 0;
        for (Nivel nivel : niveles) {
            Optional<Solucionador.Solucion> solucion = new Solucionador(nivel).resolver();
            if (solucion.isEmpty()) {
                System.out.printf("%-3d %-18s %-10s %-10s %-8s %s%n",
                        nivel.id(), nivel.nombre(), "-", nivel.optimo(), nivel.energia(), "SIN SOLUCION");
                fallas++;
                continue;
            }
            Solucionador.Solucion s = solucion.get();
            Resultado resultado = new Interprete(nivel, Programas.desdeAcciones(s.acciones())).ejecutar();
            boolean ok = resultado.estado() == Estado.EXITO;
            if (!ok) {
                fallas++;
            }
            System.out.printf("%-3d %-18s %-10d %-10d %-8d %s%n",
                    nivel.id(), nivel.nombre(), s.pasos(), s.pasos(),
                    s.energiaUsada(), ok ? "OK" : "FALLA: " + resultado.estado());
        }
        System.out.println("-".repeat(72));
        int estrellas = Puntaje.estrellas(true, 0, 6, 10);
        System.out.println(fallas == 0
                ? "Los " + niveles.size() + " niveles tienen solucion y se completan. (ejemplo de puntaje: "
                  + Puntaje.calcular(8, 6, 0, 8, 24) + " puntos, " + estrellas + " estrellas)"
                : fallas + " nivel(es) con problemas.");
        if (fallas > 0) {
            System.exit(1);
        }
    }

    /**
     * Traduce una accion del solucionador al nombre del bloque.
     *
     * @param accion accion a traducir
     * @return el nombre legible del bloque
     */
    private static String nombreDe(Solucionador.Accion accion) {
        return switch (accion) {
            case GIRAR_IZQ -> "girar izq";
            case GIRAR_DER -> "girar der";
            case AVANZAR -> "avanzar";
            case ENCENDER -> "encender";
        };
    }

    /**
     * Busca un nivel por el numero que viene en los argumentos.
     *
     * @param niveles niveles cargados
     * @param args    argumentos de la consola
     * @return el nivel pedido
     * @throws IllegalArgumentException si falta el numero o no existe ese nivel
     */
    private static Nivel buscar(List<Nivel> niveles, String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Falta el id del nivel. Ejemplo: mostrar 3");
        }
        int id = Integer.parseInt(args[1]);
        return niveles.stream()
                .filter(n -> n.id() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No existe el nivel " + id));
    }
}
