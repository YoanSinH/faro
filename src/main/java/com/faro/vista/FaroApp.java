package com.faro.vista;

import com.faro.io.LectorNiveles;
import com.faro.modelo.Nivel;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * La aplicacion JavaFX de FARO.
 *
 * <p>Se ocupa de tres cosas: cargar los niveles y el progreso una sola vez, cambiar de pantalla
 * y aplicar la hoja de estilos. Ninguna pantalla conoce a las demas: cada una pide navegacion a
 * traves de esta clase.</p>
 */
public final class FaroApp extends Application implements Navegacion {

    /** Tamano inicial de la ventana. */
    private static final int ANCHO = 1180;

    /** Alto inicial de la ventana. */
    private static final int ALTO = 800;

    private Stage escenario;
    private List<Nivel> niveles;
    private Sesion sesion;

    /**
     * Arranca la interfaz: carga datos, muestra el menu y, si se pidio una captura, la guarda.
     *
     * @param stage ventana principal que entrega JavaFX
     */
    @Override
    public void start(Stage stage) {
        this.escenario = stage;
        this.sesion = Sesion.cargar();
        this.niveles = new LectorNiveles().cargarTodos();

        stage.setTitle("FARO - La isla a oscuras");
        stage.setMinWidth(980);
        stage.setMinHeight(700);
        mostrarMenu();
        stage.show();

        capturaSiSePidio();
    }

    /**
     * Devuelve los niveles cargados.
     *
     * @return la lista de niveles en orden
     */
    @Override
    public List<Nivel> niveles() {
        return niveles;
    }

    /**
     * Devuelve el progreso de la partida.
     *
     * @return la sesion con marcas y ranking
     */
    @Override
    public Sesion sesion() {
        return sesion;
    }

    /**
     * Muestra una pantalla cualquiera.
     *
     * @param pantalla pantalla a mostrar
     */
    public void mostrar(Pantalla pantalla) {
        Parent raiz = pantalla.raiz();
        Scene escena = escenario.getScene();
        if (escena == null) {
            escena = new Scene(raiz, ANCHO, ALTO);
            escena.getStylesheets().add(hojaDeEstilos());
            escenario.setScene(escena);
        } else {
            escena.setRoot(raiz);
        }
        escenario.setTitle("FARO - " + pantalla.nombre());
    }

    /**
     * Muestra el menu principal.
     */
    @Override
    public void mostrarMenu() {
        mostrar(new PantallaMenu(this));
    }

    /**
     * Muestra la seleccion de niveles.
     */
    @Override
    public void mostrarNiveles() {
        mostrar(new PantallaNiveles(this));
    }

    /**
     * Abre un nivel.
     *
     * @param nivel nivel que se quiere jugar
     */
    @Override
    public void jugar(Nivel nivel) {
        mostrar(new PantallaJuego(this, nivel));
    }

    /**
     * Muestra el ranking.
     */
    @Override
    public void mostrarRanking() {
        mostrar(new PantallaRanking(this));
    }

    /**
     * Muestra las instrucciones.
     */
    @Override
    public void mostrarAyuda() {
        mostrar(new PantallaAyuda(this));
    }

    /**
     * Devuelve la ruta de la hoja de estilos.
     *
     * @return la URL del CSS empaquetado con la aplicacion
     */
    private String hojaDeEstilos() {
        return FaroApp.class.getResource("/com/faro/faro.css").toExternalForm();
    }

    /**
     * Guarda una captura de la pantalla cuando se arranca con {@code -Dfaro.captura}.
     *
     * <p>Es una ayuda para revisar la interfaz sin depender de una persona mirando la ventana:
     * abre una pantalla concreta, espera a que se dibuje y guarda un PNG.</p>
     */
    private void capturaSiSePidio() {
        String destino = System.getProperty("faro.captura");
        if (destino == null) {
            return;
        }
        String cual = System.getProperty("faro.pantalla", "menu");
        if (cual.startsWith("juego:") || cual.startsWith("resultado:")) {
            int id = Integer.parseInt(cual.substring(cual.indexOf(':') + 1));
            Nivel nivel = niveles.stream().filter(n -> n.id() == id).findFirst().orElse(niveles.get(0));
            PantallaJuego juego = new PantallaJuego(this, nivel);
            mostrar(juego);
            if (cual.startsWith("resultado:")) {
                juego.demostrarVictoria();
            } else if ("auto".equals(System.getProperty("faro.programa"))) {
                PauseTransition arranque = new PauseTransition(Duration.millis(400));
                arranque.setOnFinished(x -> juego.autoejecutar());
                arranque.play();
            } else if ("solucion".equals(System.getProperty("faro.programa"))) {
                juego.cargarSolucion();
            }
        } else if (cual.equals("niveles")) {
            mostrarNiveles();
        } else if (cual.equals("ranking")) {
            mostrarRanking();
        } else if (cual.equals("ayuda")) {
            mostrarAyuda();
        }

        PauseTransition espera = new PauseTransition(
                Duration.millis(Long.getLong("faro.espera", 1200L)));
        espera.setOnFinished(e -> {
            try {
                WritableImage imagen = escenario.getScene().snapshot(null);
                File salida = new File(destino);
                ImageIO.write(SwingFXUtils.fromFXImage(imagen, null), "png", salida);
                System.out.println("captura: " + salida.getAbsolutePath());
            } catch (IOException ex) {
                System.err.println("no se pudo guardar la captura: " + ex.getMessage());
            }
            Platform.exit();
        });
        espera.play();
    }
}
