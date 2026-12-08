package com.faro.vista;

import com.faro.modelo.Nivel;
import com.faro.puntaje.Puntaje;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * La tarjeta de fin de nivel.
 *
 * <p>Muestra el desglose completo del puntaje, no solo el total: la idea es que el jugador
 * entienda por que saco esos puntos y que le falto para la tercera estrella.</p>
 */
public final class PanelResultado {

    /**
     * Clase de utilidades: no se instancia.
     */
    private PanelResultado() {
    }

    /**
     * Construye la capa oscura con la tarjeta de resultado.
     *
     * @param nivel          nivel terminado
     * @param puntaje        puntaje calculado
     * @param estrellas      estrellas conseguidas
     * @param intentos       intentos fallidos
     * @param bloques        bloques usados
     * @param energiaRestante energia que quedo
     * @param app            aplicacion, para volver al menu
     * @param reintentar     accion del boton reintentar
     * @param siguiente      accion del boton siguiente nivel
     * @param guardarMarca   accion que registra las iniciales en el ranking
     * @return la capa lista para agregar a la pantalla
     */
    public static StackPane crear(Nivel nivel, int puntaje, int estrellas, int intentos,
                                  int bloques, int energiaRestante, Navegacion app,
                                  Runnable reintentar, Runnable siguiente,
                                  Consumer<String> guardarMarca) {
        Label rotulo = new Label("NIVEL COMPLETADO");
        rotulo.getStyleClass().add("rotulo");

        Label estrellasTexto = new Label("★".repeat(estrellas) + "☆".repeat(3 - estrellas));
        estrellasTexto.setStyle("-fx-font-size: 30px; -fx-text-fill: #f0a93b;");

        Label nombre = new Label(nivel.nombre());
        nombre.getStyleClass().add("nivel-nombre");
        nombre.setStyle("-fx-font-size: 22px;");

        VBox desglose = new VBox(6,
                fila("Base", String.valueOf(Puntaje.BASE)),
                fila("Intentos fallidos × " + intentos,
                        intentos == 0 ? "0" : "−" + intentos * Puntaje.POR_INTENTO_FALLIDO),
                fila("Bloques " + bloques + " (óptimo " + nivel.optimo() + ")",
                        bloques <= nivel.optimo() ? "0"
                                : "−" + (bloques - nivel.optimo()) * Puntaje.POR_BLOQUE_DE_MAS),
                fila("Energía restante " + energiaRestante + "/" + nivel.energia(),
                        "+" + Math.round(Puntaje.BONO_ENERGIA
                                * (energiaRestante / (float) nivel.energia()))));
        desglose.setPadding(new Insets(6, 0, 4, 0));

        Label totalRotulo = new Label("PUNTAJE");
        totalRotulo.getStyleClass().add("etiqueta-gris");
        Label total = new Label(String.valueOf(puntaje));
        total.setStyle("-fx-font-size: 30px; -fx-text-fill: #f0a93b; -fx-font-weight: bold;");
        Region resorte = new Region();
        HBox.setHgrow(resorte, javafx.scene.layout.Priority.ALWAYS);
        HBox lineaTotal = new HBox(totalRotulo, resorte, total);
        lineaTotal.setAlignment(Pos.BASELINE_LEFT);

        TextField iniciales = new TextField("JCN");
        iniciales.setPrefWidth(80);
        iniciales.setMaxWidth(80);
        iniciales.setStyle("-fx-background-radius: 5; -fx-font-size: 13px;");
        Button guardar = new Button("GUARDAR MARCA");
        guardar.getStyleClass().add("boton-secundario");
        Label confirmacion = new Label();
        confirmacion.getStyleClass().add("rotulo");
        guardar.setOnAction(e -> {
            guardarMarca.accept(iniciales.getText());
            guardar.setDisable(true);
            confirmacion.setText("Marca guardada en el ranking");
        });
        HBox marca = new HBox(8, iniciales, guardar, confirmacion);
        marca.setAlignment(Pos.CENTER_LEFT);
        marca.setPadding(new Insets(8, 0, 0, 0));

        Button otra = new Button("REINTENTAR");
        otra.getStyleClass().add("boton-secundario");
        otra.setOnAction(e -> reintentar.run());
        Button seguir = new Button("SIGUIENTE NIVEL ›");
        seguir.getStyleClass().add("boton-principal");
        seguir.setOnAction(e -> siguiente.run());
        Button menu = new Button("MENÚ");
        menu.getStyleClass().add("boton-secundario");
        menu.setOnAction(e -> app.mostrarMenu());
        for (Button b : new Button[]{otra, seguir, menu}) {
            b.setMinWidth(Region.USE_PREF_SIZE);
        }
        HBox botones = new HBox(10, otra, seguir, menu);
        botones.setPadding(new Insets(14, 0, 0, 0));

        VBox tarjeta = new VBox(6, rotulo, estrellasTexto, nombre, desglose, lineaTotal, marca, botones);
        tarjeta.getStyleClass().add("tarjeta-resultado");
        tarjeta.setMaxWidth(460);
        tarjeta.setMaxHeight(Region.USE_PREF_SIZE);
        tarjeta.setAlignment(Pos.CENTER_LEFT);

        StackPane velo = new StackPane(tarjeta);
        velo.getStyleClass().add("velo");
        velo.setPickOnBounds(true);
        return velo;
    }

    /**
     * Construye una linea del desglose de puntaje.
     *
     * @param concepto texto de la izquierda
     * @param valor    valor de la derecha
     * @return la fila armada
     */
    private static HBox fila(String concepto, String valor) {
        Label izquierda = new Label(concepto);
        izquierda.setStyle("-fx-font-size: 13px; -fx-text-fill: #cfdbe6;");
        Label derecha = new Label(valor);
        derecha.setStyle("-fx-font-size: 13px; -fx-text-fill: #ffffff; -fx-font-weight: bold;");
        Region resorte = new Region();
        HBox.setHgrow(resorte, javafx.scene.layout.Priority.ALWAYS);
        HBox fila = new HBox(izquierda, resorte, derecha);
        fila.setMaxWidth(360);
        return fila;
    }
}
