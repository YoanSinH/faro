package com.faro.vista;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * Las instrucciones del juego: el objetivo, los cuatro bloques y como se puntua.
 */
public final class PantallaAyuda implements Pantalla {

    private final Navegacion app;

    /**
     * Crea la pantalla de ayuda.
     *
     * @param app aplicacion, para volver al menu
     */
    public PantallaAyuda(Navegacion app) {
        this.app = app;
    }

    /**
     * Arma el arbol de nodos de la ayuda.
     *
     * @return la raiz de la pantalla
     */
    @Override
    public Parent raiz() {
        Label titulo = new Label("Cómo jugar");
        titulo.getStyleClass().add("nivel-nombre");
        titulo.setStyle("-fx-font-size: 30px;");

        VBox contenido = new VBox(14,
                titulo,
                parrafo("Vos no movés al farero: escribís el programa que lo mueve. Arrastrá bloques a la lista de la derecha, apretá EJECUTAR y mirá qué pasa. Si el plan falla, se corrige y se vuelve a probar."),
                seccion("El objetivo"),
                parrafo("Encender todos los faros del nivel y volver a la base. Solo se enciende el faro que está justo enfrente del farero."),
                seccion("Los bloques"),
                parrafo("avanzar — mueve una celda hacia donde mira y gasta 1 de energía."),
                parrafo("girar izq / girar der — cambia la orientación sin moverse y no gasta energía."),
                parrafo("encender — enciende el faro de la celda de enfrente, sin gastar energía."),
                seccion("La niebla"),
                parrafo("Solo ves lo que iluminás. La base y las dos celdas alrededor del farero se ven siempre; cada faro encendido abre un radio de tres celdas."),
                seccion("Cómo se puntúa"),
                parrafo("Empieza en 1.000 puntos, se descuentan 50 por intento fallido y 10 por cada bloque de más sobre el óptimo, y se suman hasta 200 por la energía que te queda."),
                parrafo("★ por completar, ★★ por completar sin fallar, ★★★ por completar sin fallar conservando el 60% de la energía inicial."),
                seccion("Atajos"),
                parrafo("Enter ejecuta o pausa. Supr borra el último bloque. Retroceso vuelve al menú.")
        );
        contenido.setPadding(new Insets(36, 48, 36, 48));
        contenido.setMaxWidth(760);

        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0b1622; -fx-background-color: #0b1622;");
        scroll.setPadding(new Insets(0));

        Button volver = new Button("VOLVER");
        volver.getStyleClass().add("boton-secundario");
        volver.setOnAction(e -> app.mostrarMenu());

        VBox raiz = new VBox(scroll, volver);
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        VBox.setMargin(volver, new Insets(0, 0, 24, 48));
        raiz.getStyleClass().add("pantalla");
        return raiz;
    }

    /**
     * Crea un subtitulo de seccion.
     *
     * @param texto texto del subtitulo
     * @return la etiqueta configurada
     */
    private Label seccion(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("valor-ambar");
        etiqueta.setStyle("-fx-font-size: 13px;");
        return etiqueta;
    }

    /**
     * Crea un parrafo de texto.
     *
     * @param texto contenido del parrafo
     * @return la etiqueta configurada
     */
    private Label parrafo(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("texto");
        etiqueta.setWrapText(true);
        return etiqueta;
    }

    /**
     * Devuelve el nombre de la pantalla.
     *
     * @return el texto que se muestra en la barra de la ventana
     */
    @Override
    public String nombre() {
        return "Cómo jugar";
    }
}
