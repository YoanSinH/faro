package com.faro.vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * El menu principal: el titulo, cuatro accesos y nada mas.
 *
 * <p>El fondo se dibuja en un lienzo para que la isla y el haz del faro formen parte de la
 * identidad del juego sin depender de archivos de imagen.</p>
 */
public final class PantallaMenu implements Pantalla {

    private final Navegacion app;

    /**
     * Crea el menu.
     *
     * @param app aplicacion, para pedir el cambio de pantalla
     */
    public PantallaMenu(Navegacion app) {
        this.app = app;
    }

    /**
     * Arma el arbol de nodos del menu.
     *
     * @return la raiz de la pantalla
     */
    @Override
    public Parent raiz() {
        Canvas fondo = new Canvas(1180, 800);
        dibujarNoche(fondo.getGraphicsContext2D(), 1180, 800);
        fondo.widthProperty().addListener((o, a, b) -> dibujarNoche(fondo.getGraphicsContext2D(), b.doubleValue(), fondo.getHeight()));
        fondo.heightProperty().addListener((o, a, b) -> dibujarNoche(fondo.getGraphicsContext2D(), fondo.getWidth(), b.doubleValue()));

        Label marca = new Label("FARO");
        marca.getStyleClass().add("titulo-marca");
        Label sub = new Label("LA ISLA A OSCURAS");
        sub.getStyleClass().add("subtitulo-marca");
        Label lema = new Label("Escribí el programa. Encendé los faros. Volvé a la base.");
        lema.getStyleClass().add("lema");

        Button jugar = new Button("JUGAR");
        jugar.getStyleClass().add("boton-principal");
        jugar.setPrefWidth(300);
        jugar.setOnAction(e -> app.mostrarNiveles());

        Button niveles = secundario("NIVELES", app::mostrarNiveles);
        Button ayuda = secundario("CÓMO JUGAR", app::mostrarAyuda);
        Button ranking = secundario("RANKING", app::mostrarRanking);

        Region aire = new Region();
        aire.setMinHeight(10);
        Region aire2 = new Region();
        aire2.setMinHeight(10);
        VBox.setVgrow(aire, javafx.scene.layout.Priority.NEVER);

        Region resorte = new Region();
        VBox.setVgrow(resorte, javafx.scene.layout.Priority.ALWAYS);

        Label pie = new Label("1 jugador  ·  " + app.niveles().size() + " niveles  ·  v1.0");
        pie.getStyleClass().add("pie");

        VBox contenido = new VBox(10, marca, sub, aire, lema, aire2, jugar, niveles, ayuda, ranking,
                resorte, pie);
        contenido.setPadding(new Insets(56, 40, 34, 92));
        contenido.setMaxWidth(560);
        contenido.setMaxHeight(Double.MAX_VALUE);
        contenido.setAlignment(Pos.TOP_LEFT);

        StackPane raiz = new StackPane(fondo, contenido);
        StackPane.setAlignment(contenido, Pos.CENTER_LEFT);
        raiz.getStyleClass().add("pantalla");
        return raiz;
    }

    /**
     * Crea un boton secundario del menu.
     *
     * @param texto  texto del boton
     * @param accion que hace al pulsarlo
     * @return el boton configurado
     */
    private Button secundario(String texto, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().add("boton-secundario");
        boton.setPrefWidth(300);
        boton.setOnAction(e -> accion.run());
        return boton;
    }

    /**
     * Dibuja el cielo, el mar, la isla y el haz del faro.
     *
     * @param g contexto grafico del lienzo
     * @param ancho ancho disponible
     * @param alto  alto disponible
     */
    private void dibujarNoche(GraphicsContext g, double ancho, double alto) {
        g.clearRect(0, 0, ancho, alto);
        g.setFill(Color.web("#0b1622"));
        g.fillRect(0, 0, ancho, alto);

        g.setFill(Color.web("#cfe0ee", 0.55));
        double[][] estrellas = {{0.07, 0.12}, {0.15, 0.07}, {0.23, 0.17}, {0.34, 0.10}, {0.44, 0.05},
                {0.55, 0.13}, {0.63, 0.08}, {0.72, 0.16}, {0.81, 0.09}, {0.90, 0.14}, {0.12, 0.24},
                {0.29, 0.25}, {0.48, 0.22}, {0.68, 0.23}, {0.86, 0.26}};
        for (double[] e : estrellas) {
            g.fillOval(e[0] * ancho, e[1] * alto, 2, 2);
        }

        double horizonte = alto * 0.66;
        g.setFill(Color.web("#081520"));
        g.fillRect(0, horizonte, ancho, alto - horizonte);

        g.setStroke(Color.web("#122c3e"));
        g.setLineWidth(1);
        for (int i = 0; i < 5; i++) {
            double y = horizonte + 18 + i * 34;
            g.strokeLine(0, y, ancho, y);
        }

        double base = ancho * 0.80;
        g.setFill(Color.web("#0e2030"));
        g.fillPolygon(new double[]{base - 130, base + 120, base + 180, base - 190},
                new double[]{horizonte, horizonte, horizonte + 24, horizonte + 24}, 4);

        g.setFill(Color.web("#2b4358"));
        g.fillPolygon(new double[]{base - 22, base + 22, base + 30, base - 30},
                new double[]{horizonte - 110, horizonte - 110, horizonte, horizonte}, 4);
        g.setFill(Color.web("#3a556c"));
        g.fillRect(base - 30, horizonte - 124, 60, 16);
        g.setFill(Color.web("#f0a93b"));
        g.fillOval(base - 7, horizonte - 138, 14, 14);
        g.setFill(Color.web("#f0a93b", 0.07));
        g.fillOval(base - 70, horizonte - 200, 140, 140);

        g.setFill(Color.web("#f0a93b", 0.13));
        g.fillPolygon(new double[]{base + 6, ancho - 10, ancho - 10},
                new double[]{horizonte - 132, horizonte - 200, horizonte - 40}, 3);
    }

    /**
     * Devuelve el nombre de la pantalla.
     *
     * @return el texto que se muestra en la barra de la ventana
     */
    @Override
    public String nombre() {
        return "Menú";
    }
}
