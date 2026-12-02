package com.faro.vista;

import com.faro.modelo.Nivel;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

import java.util.List;

/**
 * El ranking por nivel: las diez mejores marcas guardadas en disco.
 */
public final class PantallaRanking implements Pantalla {

    private final Navegacion app;

    /**
     * Crea la pantalla de ranking.
     *
     * @param app aplicacion, para consultar el progreso y volver al menu
     */
    public PantallaRanking(Navegacion app) {
        this.app = app;
    }

    /**
     * Arma el arbol de nodos del ranking.
     *
     * @return la raiz de la pantalla
     */
    @Override
    public Parent raiz() {
        Label titulo = new Label("Ranking");
        titulo.getStyleClass().add("nivel-nombre");
        titulo.setStyle("-fx-font-size: 28px;");
        Label sub = new Label("Las diez mejores marcas de cada nivel, guardadas en esta computadora.");
        sub.getStyleClass().add("texto-tenue");

        ComboBox<Nivel> selector = new ComboBox<>(FXCollections.observableArrayList(app.niveles()));
        selector.setConverter(new StringConverter<>() {
            /**
             * Muestra el nivel como numero y nombre.
             *
             * @param nivel nivel a mostrar
             * @return el texto de la lista
             */
            @Override
            public String toString(Nivel nivel) {
                return nivel == null ? "" : nivel.id() + " · " + nivel.nombre();
            }

            /**
             * Convierte el texto de la lista en un nivel.
             *
             * @param texto texto seleccionado
             * @return {@code null}, porque la lista no se edita a mano
             */
            @Override
            public Nivel fromString(String texto) {
                return null;
            }
        });
        selector.getSelectionModel().selectFirst();
        selector.setPrefWidth(260);

        TableView<Sesion.Registro> tabla = new TableView<>();
        tabla.getStyleClass().add("tabla");
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setItems(FXCollections.observableArrayList());

        TableColumn<Sesion.Registro, String> puesto = new TableColumn<>("#");
        puesto.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                String.valueOf(tabla.getItems().indexOf(c.getValue()) + 1)));
        puesto.setPrefWidth(50);

        TableColumn<Sesion.Registro, String> iniciales = new TableColumn<>("JUGADOR");
        iniciales.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().iniciales));
        iniciales.setPrefWidth(140);

        TableColumn<Sesion.Registro, String> puntos = new TableColumn<>("PUNTAJE");
        puntos.setCellValueFactory(c -> new ReadOnlyStringWrapper(String.valueOf(c.getValue().puntaje)));
        puntos.setPrefWidth(140);

        TableColumn<Sesion.Registro, String> fecha = new TableColumn<>("FECHA");
        fecha.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().fecha));
        fecha.setPrefWidth(160);

        tabla.getColumns().addAll(puesto, iniciales, puntos, fecha);

        Runnable refrescar = () -> {
            Nivel elegido = selector.getValue();
            List<Sesion.Registro> filas = elegido == null ? List.of() : app.sesion().ranking(elegido.id());
            tabla.setItems(FXCollections.observableArrayList(filas));
            tabla.refresh();
        };
        selector.setOnAction(e -> refrescar.run());
        refrescar.run();

        Label vacio = new Label("Todavía no hay marcas en este nivel.");
        vacio.getStyleClass().add("texto-tenue");
        tabla.setPlaceholder(vacio);

        Button volver = new Button("← MENÚ");
        volver.getStyleClass().add("boton-secundario");
        volver.setOnAction(e -> app.mostrarMenu());

        Region resorte = new Region();
        HBox.setHgrow(resorte, Priority.ALWAYS);
        HBox barra = new HBox(12, volver, resorte, selector);
        barra.setAlignment(Pos.CENTER_LEFT);

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(28, 40, 28, 40));
        raiz.setTop(new javafx.scene.layout.VBox(10, barra, titulo, sub));
        raiz.setCenter(tabla);
        BorderPane.setMargin(tabla, new Insets(18, 0, 0, 0));
        raiz.getStyleClass().add("pantalla");
        return raiz;
    }

    /**
     * Devuelve el nombre de la pantalla.
     *
     * @return el texto que se muestra en la barra de la ventana
     */
    @Override
    public String nombre() {
        return "Ranking";
    }
}
