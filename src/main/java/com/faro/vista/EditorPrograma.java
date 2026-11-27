package com.faro.vista;

import com.faro.motor.Avanzar;
import com.faro.motor.Encender;
import com.faro.motor.Girar;
import com.faro.motor.Instruccion;
import com.faro.motor.Programa;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * El editor de bloques del jugador.
 *
 * <p>La lista de la izquierda es el programa; la paleta de abajo, los bloques disponibles. Los
 * bloques se agregan haciendo clic o arrastrandolos, y se pueden quitar de a uno. El editor no
 * ejecuta nada: solo arma el {@link Programa} que el motor va a correr.</p>
 */
public final class EditorPrograma extends VBox {

    private final int presupuesto;

    private final VBox lista = new VBox(5);
    private final Label contador = new Label();
    private final List<Instruccion> bloques = new ArrayList<>();

    /**
     * Crea el editor para un nivel.
     *
     * @param presupuesto cantidad de bloques que permite el nivel
     */
    public EditorPrograma(int presupuesto) {
        this.presupuesto = presupuesto;
        getStyleClass().add("panel");
        setPadding(new Insets(14));
        setSpacing(10);

        Label titulo = new Label("TU PROGRAMA");
        titulo.getStyleClass().add("etiqueta-gris");
        contador.getStyleClass().add("texto-tenue");

        Region resorte = new Region();
        HBox.setHgrow(resorte, Priority.ALWAYS);
        HBox encabezado = new HBox(8, titulo, resorte, contador);
        encabezado.setAlignment(Pos.CENTER_LEFT);

        lista.setPadding(new Insets(2));
        ScrollPane scroll = new ScrollPane(lista);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(260);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Label vacio = new Label("Arrastrá bloques acá");
        vacio.getStyleClass().add("texto-tenue");
        lista.getChildren().add(vacio);
        lista.setAlignment(Pos.TOP_LEFT);

        lista.setOnDragOver(e -> {
            if (e.getDragboard().hasString()) {
                e.acceptTransferModes(TransferMode.COPY);
            }
            e.consume();
        });
        lista.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            boolean listo = false;
            if (db.hasString()) {
                agregar(bloquePorNombre(db.getString()));
                listo = true;
            }
            e.setDropCompleted(listo);
            e.consume();
        });

        Label etiquetaPaleta = new Label("BLOQUES DISPONIBLES");
        etiquetaPaleta.getStyleClass().add("etiqueta-gris");
        VBox paleta = new VBox(6, etiquetaPaleta,
                chip("avanzar"), chip("girar izq"), chip("girar der"), chip("encender"));
        paleta.getStyleClass().add("paleta");

        getChildren().addAll(encabezado, scroll, paleta);
        actualizarContador();
    }

    /**
     * Agrega un bloque al final del programa si entra en el presupuesto.
     *
     * @param instruccion bloque a agregar
     */
    public void agregar(Instruccion instruccion) {
        if (bloques.size() >= presupuesto) {
            return;
        }
        bloques.add(instruccion);
        redibujar();
    }

    /**
     * Quita el ultimo bloque del programa.
     */
    public void quitarUltimo() {
        if (!bloques.isEmpty()) {
            bloques.remove(bloques.size() - 1);
            redibujar();
        }
    }

    /**
     * Borra todos los bloques.
     */
    public void limpiar() {
        bloques.clear();
        redibujar();
    }

    /**
     * Carga un programa completo, reemplazando el actual.
     *
     * @param programa programa a mostrar
     */
    public void cargar(Programa programa) {
        bloques.clear();
        bloques.addAll(programa.instrucciones());
        redibujar();
    }

    /**
     * Devuelve el programa armado.
     *
     * @return el programa con los bloques en orden
     */
    public Programa programa() {
        return new Programa(List.copyOf(bloques));
    }

    /**
     * Resalta el bloque que se esta ejecutando.
     *
     * @param instruccion bloque activo, o {@code null} para quitar el resaltado
     */
    public void resaltar(Instruccion instruccion) {
        for (int i = 0; i < lista.getChildren().size(); i++) {
            var nodo = lista.getChildren().get(i);
            nodo.getStyleClass().remove("bloque-activo");
            if (instruccion != null && i < bloques.size() && bloques.get(i) == instruccion) {
                nodo.getStyleClass().add("bloque-activo");
            }
        }
    }

    /**
     * Indica cuantos bloques se usaron.
     *
     * @return la cantidad de bloques del programa
     */
    public int cantidad() {
        return bloques.size();
    }

    /**
     * Vuelve a dibujar la lista de bloques.
     */
    private void redibujar() {
        lista.getChildren().clear();
        if (bloques.isEmpty()) {
            Label vacio = new Label("Arrastrá bloques acá");
            vacio.getStyleClass().add("texto-tenue");
            lista.getChildren().add(vacio);
        }
        for (int i = 0; i < bloques.size(); i++) {
            lista.getChildren().add(fila(bloques.get(i), i + 1));
        }
        actualizarContador();
    }

    /**
     * Construye la fila de un bloque del programa.
     *
     * @param instruccion bloque a mostrar
     * @param numero      posicion dentro del programa
     * @return la fila armada
     */
    private HBox fila(Instruccion instruccion, int numero) {
        Label orden = new Label(String.valueOf(numero));
        orden.getStyleClass().add("bloque-numero");
        orden.setMinWidth(18);

        HBox bloque = new HBox(8, orden, new Label(instruccion.texto()));
        bloque.getStyleClass().add("bloque");
        ((Label) bloque.getChildren().get(1)).getStyleClass().add("texto-bloque");
        Region barra = new Region();
        barra.setPrefWidth(4);
        barra.setMinHeight(18);
        barra.setBackground(new javafx.scene.layout.Background(
                new javafx.scene.layout.BackgroundFill(colorDe(instruccion), new javafx.scene.layout.CornerRadii(2), Insets.EMPTY)));
        bloque.getChildren().add(0, barra);
        HBox.setHgrow(bloque, Priority.ALWAYS);
        bloque.setMaxWidth(Double.MAX_VALUE);
        bloque.setOnMouseClicked(e -> {
            bloques.remove(instruccion);
            redibujar();
        });
        return bloque;
    }

    /**
     * Construye un bloque de la paleta, que se puede arrastrar o agregar con un clic.
     *
     * @param nombre nombre del bloque
     * @return el nodo de la paleta
     */
    private HBox chip(String nombre) {
        Label texto = new Label(nombre);
        texto.getStyleClass().add("texto-bloque");
        Region barra = new Region();
        barra.setPrefWidth(4);
        barra.setMinHeight(16);
        barra.setBackground(new javafx.scene.layout.Background(
                new javafx.scene.layout.BackgroundFill(colorDe(bloquePorNombre(nombre)),
                        new javafx.scene.layout.CornerRadii(2), Insets.EMPTY)));

        HBox chip = new HBox(8, barra, texto);
        chip.getStyleClass().add("bloque");
        chip.setMaxWidth(Double.MAX_VALUE);

        chip.setOnDragDetected(e -> {
            Dragboard db = chip.startDragAndDrop(TransferMode.COPY);
            ClipboardContent contenido = new ClipboardContent();
            contenido.putString(nombre);
            db.setContent(contenido);
            e.consume();
        });
        chip.setOnMouseClicked(e -> agregar(bloquePorNombre(nombre)));
        return chip;
    }

    /**
     * Traduce el nombre de un bloque a su instruccion.
     *
     * @param nombre nombre visible del bloque
     * @return la instruccion correspondiente
     */
    private Instruccion bloquePorNombre(String nombre) {
        return switch (nombre) {
            case "girar izq" -> Girar.IZQUIERDA;
            case "girar der" -> Girar.DERECHA;
            case "encender" -> Encender.INSTANCIA;
            default -> Avanzar.INSTANCIA;
        };
    }

    /**
     * Devuelve el color con el que se pinta un bloque.
     *
     * @param instruccion bloque a colorear
     * @return el color del tipo de bloque
     */
    private Color colorDe(Instruccion instruccion) {
        if (instruccion instanceof Encender) {
            return Color.web("#f0a93b");
        }
        if (instruccion instanceof Girar) {
            return Color.web("#6f8fa8");
        }
        return Color.web("#35c3b0");
    }

    /**
     * Actualiza el contador de bloques del encabezado.
     */
    private void actualizarContador() {
        contador.setText(bloques.size() + " / " + presupuesto + " bloques");
    }
}
