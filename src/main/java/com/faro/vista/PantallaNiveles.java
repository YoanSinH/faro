package com.faro.vista;

import com.faro.modelo.Nivel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * La seleccion de nivel: una tarjeta por nivel, con las estrellas ya conseguidas.
 */
public final class PantallaNiveles implements Pantalla {

    private final Navegacion app;

    /**
     * Crea la pantalla de seleccion.
     *
     * @param app aplicacion, para abrir el nivel elegido
     */
    public PantallaNiveles(Navegacion app) {
        this.app = app;
    }

    /**
     * Arma el arbol de nodos de la seleccion de niveles.
     *
     * @return la raiz de la pantalla
     */
    @Override
    public Parent raiz() {
        Label titulo = new Label("Elegí un nivel");
        titulo.getStyleClass().add("nivel-nombre");
        titulo.setStyle("-fx-font-size: 28px;");

        int completados = app.sesion().nivelesCompletados(app.niveles());
        Label progreso = new Label(completados + " de " + app.niveles().size() + " completados");
        progreso.getStyleClass().add("texto-tenue");

        Button volver = new Button("← MENÚ");
        volver.getStyleClass().add("boton-secundario");
        volver.setOnAction(e -> app.mostrarMenu());

        Region resorte = new Region();
        HBox.setHgrow(resorte, Priority.ALWAYS);
        HBox encabezado = new HBox(16, volver, resorte, progreso);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        FlowPane grilla = new FlowPane(16, 16);
        grilla.setPrefWrapLength(1100);
        grilla.setAlignment(Pos.TOP_CENTER);
        for (Nivel nivel : app.niveles()) {
            grilla.getChildren().add(tarjeta(nivel));
        }

        VBox cuerpo = new VBox(10, titulo, grilla);
        VBox.setVgrow(grilla, Priority.ALWAYS);

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(28, 40, 28, 40));
        VBox arriba = new VBox(14, encabezado, cuerpo);
        BorderPane.setMargin(arriba, new Insets(0, 0, 0, 0));
        raiz.setTop(arriba);
        raiz.getStyleClass().add("pantalla");
        return raiz;
    }

    /**
     * Construye la tarjeta de un nivel.
     *
     * @param nivel nivel a mostrar
     * @return el nodo de la tarjeta
     */
    private VBox tarjeta(Nivel nivel) {
        Label numero = new Label("NIVEL " + nivel.id());
        numero.getStyleClass().add("etiqueta-gris");

        Label nombre = new Label(nivel.nombre());
        nombre.getStyleClass().add("texto");
        nombre.setWrapText(true);
        nombre.setMinHeight(34);

        Sesion.Marca marca = app.sesion().marca(nivel.id());
        int estrellas = marca == null ? 0 : marca.estrellas;
        Label estrellasTexto = new Label("★".repeat(estrellas) + "☆".repeat(3 - estrellas));
        estrellasTexto.getStyleClass().add(estrellas > 0 ? "estrellas" : "estrellas-vacio");

        Label detalle = new Label(marca == null ? "sin jugar"
                : marca.mejorPuntaje + " pts · " + marca.bloques + " bloques");
        detalle.getStyleClass().add("texto-tenue");

        VBox tarjeta = new VBox(6, numero, nombre, estrellasTexto, detalle);
        tarjeta.getStyleClass().add("tarjeta-nivel");
        tarjeta.setPrefWidth(252);
        tarjeta.setPrefHeight(148);
        tarjeta.setOnMouseClicked(e -> app.jugar(nivel));
        return tarjeta;
    }

    /**
     * Devuelve el nombre de la pantalla.
     *
     * @return el texto que se muestra en la barra de la ventana
     */
    @Override
    public String nombre() {
        return "Niveles";
    }
}
