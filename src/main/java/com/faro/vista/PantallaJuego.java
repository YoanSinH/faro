package com.faro.vista;

import com.faro.herramientas.Programas;
import com.faro.herramientas.Solucionador;
import com.faro.modelo.Nivel;
import com.faro.motor.Estado;
import com.faro.motor.Interprete;
import com.faro.puntaje.Puntaje;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.Optional;

/**
 * La pantalla de juego: el tablero al centro, el estado a la izquierda y el editor a la derecha.
 *
 * <p>La pantalla no ejecuta reglas: crea un {@link Interprete} y le pide un paso por vez desde
 * una linea de tiempo. Todo lo que se ve sale del contexto que devuelve el motor.</p>
 */
public final class PantallaJuego implements Pantalla {

    private static final Duration PASO_BASE = Duration.millis(420);

    private final Navegacion app;
    private final Nivel nivel;
    private final EditorPrograma editor;
    private final TableroView tableroView;

    private final Label energia = new Label();
    private final Label faros = new Label();
    private final Label mensaje = new Label();
    private final ProgressBar barraEnergia = new ProgressBar(1);
    private final StackPane raiz = new StackPane();

    private Interprete interprete;
    private Timeline animacion;
    private int intentosFallidos;
    private boolean resultadoVisible;

    /**
     * Crea la pantalla de un nivel.
     *
     * @param app   aplicacion, para navegar
     * @param nivel nivel que se va a jugar
     */
    public PantallaJuego(Navegacion app, Nivel nivel) {
        this.app = app;
        this.nivel = nivel;
        this.tableroView = new TableroView(nivel.tablero(), 520);
        this.editor = new EditorPrograma(nivel.bloques());
    }

    /**
     * Arma el arbol de nodos de la pantalla de juego.
     *
     * @return la raiz de la pantalla
     */
    @Override
    public Parent raiz() {
        BorderPane marco = new BorderPane();
        marco.getStyleClass().add("pantalla");
        marco.setPadding(new Insets(20, 26, 20, 26));
        marco.setTop(encabezado());
        marco.setCenter(cuerpo());
        marco.setBottom(pie());

        raiz.getChildren().add(marco);
        raiz.getStyleClass().add("pantalla");
        raiz.getStylesheets().add(FaroApp.class.getResource("/com/faro/faro.css").toExternalForm());

        prepararIntento();
        raiz.sceneProperty().addListener((o, antes, despues) -> {
            if (despues != null) {
                despues.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.ENTER) {
                        alternarEjecucion();
                    } else if (e.getCode() == KeyCode.BACK_SPACE || e.getCode() == KeyCode.DELETE) {
                        editor.quitarUltimo();
                    } else if (e.getCode() == KeyCode.ESCAPE) {
                        app.mostrarNiveles();
                    }
                });
            }
        });
        return raiz;
    }

    /**
     * Construye la barra superior con el titulo y los contadores.
     *
     * @return la barra armada
     */
    private HBox encabezado() {
        Button volver = new Button("← NIVELES");
        volver.getStyleClass().add("boton-secundario");
        volver.setOnAction(e -> {
            detener();
            app.mostrarNiveles();
        });

        Label rotulo = new Label("NIVEL " + nivel.id() + " DE " + app.niveles().size());
        rotulo.getStyleClass().add("etiqueta-gris");
        Label nombre = new Label(nivel.nombre());
        nombre.getStyleClass().add("nivel-nombre");
        VBox titulos = new VBox(2, rotulo, nombre);

        Region resorte = new Region();
        HBox.setHgrow(resorte, Priority.ALWAYS);

        Label etiquetaEnergia = new Label("ENERGÍA");
        etiquetaEnergia.getStyleClass().add("etiqueta-gris");
        energia.getStyleClass().add("valor-ambar");
        VBox cajaEnergia = new VBox(2, etiquetaEnergia, energia);

        Label etiquetaFaros = new Label("FAROS");
        etiquetaFaros.getStyleClass().add("etiqueta-gris");
        faros.getStyleClass().add("valor");
        VBox cajaFaros = new VBox(2, etiquetaFaros, faros);

        HBox barra = new HBox(18, volver, titulos, resorte, cajaEnergia, cajaFaros);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(0, 0, 14, 0));
        return barra;
    }

    /**
     * Construye el cuerpo: estado, tablero y editor.
     *
     * @return el contenedor central
     */
    private HBox cuerpo() {
        VBox estado = panelEstado();
        StackPane tablero = new StackPane(tableroView);
        tablero.setStyle("-fx-background-color: #08121c; -fx-background-radius: 10;");
        tablero.setPadding(new Insets(12));
        tablero.setMaxSize(560, 560);
        tablero.setAlignment(Pos.CENTER);

        VBox centro = new VBox(tablero);
        centro.setAlignment(Pos.CENTER);
        HBox.setHgrow(centro, Priority.ALWAYS);

        HBox fila = new HBox(16, estado, centro, editor);
        fila.setAlignment(Pos.TOP_CENTER);
        return fila;
    }

    /**
     * Construye el panel de estado del nivel.
     *
     * @return el panel armado
     */
    private VBox panelEstado() {
        Label titulo = new Label("OBJETIVO");
        titulo.getStyleClass().add("etiqueta-gris");

        int total = nivel.objetivo().faros();
        Label objetivo = new Label("Encender " + total + (total == 1 ? " faro" : " faros")
                + (nivel.objetivo().volverALaBase() ? " y volver a la base." : "."));
        objetivo.getStyleClass().add("texto");
        objetivo.setWrapText(true);

        Label etiquetaEnergia = new Label("ENERGÍA");
        etiquetaEnergia.getStyleClass().add("etiqueta-gris");
        barraEnergia.setPrefWidth(180);
        barraEnergia.setStyle("-fx-accent: #f0a93b;");

        Label etiquetaVelocidad = new Label("VELOCIDAD");
        etiquetaVelocidad.getStyleClass().add("etiqueta-gris");
        HBox velocidades = new HBox(6);
        for (int factor : new int[]{1, 2, 4}) {
            Button b = new Button("×" + factor);
            b.getStyleClass().add("boton-secundario");
            b.setOnAction(e -> {
                if (animacion != null) {
                    animacion.setRate(factor);
                }
            });
            velocidades.getChildren().add(b);
        }

        VBox panel = new VBox(10, titulo, objetivo, new Label(" "), etiquetaEnergia, barraEnergia,
                new Label(" "), etiquetaVelocidad, velocidades);
        panel.getStyleClass().add("panel");
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(210);
        panel.setMaxHeight(420);
        return panel;
    }

    /**
     * Construye la barra inferior con el mensaje y los botones de ejecucion.
     *
     * @return la barra armada
     */
    private HBox pie() {
        mensaje.getStyleClass().add("aviso");
        mensaje.setMaxWidth(520);
        mensaje.setVisible(false);
        mensaje.setManaged(false);

        Button ejecutar = new Button("▶  EJECUTAR");
        ejecutar.getStyleClass().add("boton-principal");
        ejecutar.setOnAction(e -> alternarEjecucion());

        Button paso = new Button("PASO");
        paso.getStyleClass().add("boton-secundario");
        paso.setOnAction(e -> {
            detener();
            unPaso();
        });

        Button reiniciar = new Button("REINICIAR");
        reiniciar.getStyleClass().add("boton-secundario");
        reiniciar.setOnAction(e -> {
            detener();
            prepararIntento();
            avisar("Listo para probar de nuevo.", false);
        });

        Region resorte = new Region();
        HBox.setHgrow(resorte, Priority.ALWAYS);

        HBox barra = new HBox(12, mensaje, resorte, paso, reiniciar, ejecutar);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(14, 0, 0, 0));
        return barra;
    }

    /**
     * Arranca o pausa la ejecucion animada.
     */
    private void alternarEjecucion() {
        if (resultadoVisible) {
            return;
        }
        if (animacion != null && animacion.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            animacion.pause();
            avisar("Pausa. Enter para seguir.", false);
            return;
        }
        if (editor.cantidad() == 0) {
            avisar("Primero armá un programa: arrastrá bloques a la lista.", true);
            return;
        }
        if (interprete == null || interprete.estado().termino()) {
            prepararIntento();
        }
        if (animacion == null) {
            animacion = new Timeline(new KeyFrame(PASO_BASE, e -> unPaso()));
            animacion.setCycleCount(Timeline.INDEFINITE);
        }
        animacion.play();
    }

    /**
     * Ejecuta un solo paso del interprete y actualiza la pantalla.
     */
    private void unPaso() {
        if (interprete == null) {
            return;
        }
        if (interprete.estado().termino()) {
            return;
        }
        Estado estado = interprete.paso();
        actualizarVista();
        if (estado.termino()) {
            detener();
            finDeIntento(estado);
        }
    }

    /**
     * Detiene la animacion si esta corriendo.
     */
    private void detener() {
        if (animacion != null) {
            animacion.stop();
        }
    }

    /**
     * Crea un interprete nuevo con el programa actual del editor.
     */
    private void prepararIntento() {
        interprete = new Interprete(nivel, editor.programa());
        resultadoVisible = false;
        actualizarVista();
    }

    /**
     * Refresca el tablero, los contadores y el bloque resaltado.
     */
    private void actualizarVista() {
        if (interprete == null) {
            return;
        }
        var contexto = interprete.contexto();
        tableroView.actualizar(contexto, Niebla.visibles(nivel.tablero(), contexto.posicion(),
                contexto.farosEncendidos()));
        energia.setText(contexto.energiaRestante() + " / " + nivel.energia());
        faros.setText(contexto.farosEncendidosTotal() + " / " + nivel.objetivo().faros());
        barraEnergia.setProgress(contexto.energiaRestante() / (double) nivel.energia());
        editor.resaltar(interprete.instruccionActual().orElse(null));
    }

    /**
     * Cierra el intento: muestra el resultado o explica el error.
     *
     * @param estado estado final de la ejecucion
     */
    private void finDeIntento(Estado estado) {
        if (estado == Estado.EXITO) {
            mostrarResultado();
            return;
        }
        intentosFallidos++;
        var contexto = interprete.contexto();
        String texto = switch (estado) {
            case CHOQUE -> "Chocaste en el paso " + contexto.instruccionesEjecutadas()
                    + ": revisá qué pasa justo antes de ese bloque.";
            case SIN_ENERGIA -> "El farero se quedó sin batería con "
                    + (nivel.objetivo().faros() - contexto.farosEncendidosTotal()) + " faros por encender.";
            default -> "Se terminaron las instrucciones y quedaban "
                    + (nivel.objetivo().faros() - contexto.farosEncendidosTotal()) + " faros apagados.";
        };
        avisar(texto + " Intentos fallidos: " + intentosFallidos + ".", true);
    }

    /**
     * Muestra la tarjeta de fin de nivel con el puntaje y las estrellas.
     */
    private void mostrarResultado() {
        var contexto = interprete.contexto();
        int bloques = editor.cantidad();
        int puntaje = Puntaje.calcular(bloques, nivel.optimo(), intentosFallidos,
                contexto.energiaRestante(), nivel.energia());
        int estrellas = Puntaje.estrellas(true, intentosFallidos, contexto.energiaRestante(),
                nivel.energia());
        app.sesion().registrar(nivel.id(), estrellas, puntaje, bloques);

        resultadoVisible = true;
        raiz.getChildren().add(PanelResultado.crear(nivel, puntaje, estrellas, intentosFallidos,
                bloques, contexto.energiaRestante(), app, this::reiniciarNivel, this::siguienteNivel,
                iniciales -> app.sesion().anotarRanking(nivel.id(), iniciales, puntaje)));
    }

    /**
     * Vuelve a empezar el nivel sin perder el programa armado.
     */
    private void reiniciarNivel() {
        raiz.getChildren().removeIf(n -> n.getStyleClass().contains("velo"));
        intentosFallidos = 0;
        detener();
        prepararIntento();
        avisar("Nivel reiniciado. El programa quedó como estaba.", false);
    }

    /**
     * Abre el nivel siguiente, si existe.
     */
    private void siguienteNivel() {
        Optional<Nivel> siguiente = app.niveles().stream()
                .filter(n -> n.id() == nivel.id() + 1)
                .findFirst();
        siguiente.ifPresentOrElse(app::jugar, app::mostrarNiveles);
    }

    /**
     * Muestra un aviso en la barra inferior.
     *
     * @param texto mensaje a mostrar
     * @param error indica si el mensaje describe un error
     */
    private void avisar(String texto, boolean error) {
        mensaje.setText(texto);
        mensaje.setVisible(true);
        mensaje.setManaged(true);
        mensaje.getStyleClass().removeAll("aviso-error");
        if (error) {
            mensaje.getStyleClass().add("aviso-error");
        }
    }

    /**
     * Carga la solucion del nivel y la ejecuta con la animacion real.
     *
     * <p>Se usa para probar el camino completo del boton Ejecutar sin una persona
     * apretando el boton.</p>
     */
    public void autoejecutar() {
        cargarSolucion();
        if (animacion == null) {
            animacion = new Timeline(new KeyFrame(PASO_BASE, e -> unPaso()));
            animacion.setCycleCount(Timeline.INDEFINITE);
        }
        animacion.setRate(8);
        alternarEjecucion();
    }

    /**
     * Carga en el editor el programa optimo del nivel, sin ejecutarlo.
     *
     * <p>Se usa para revisar la pantalla con un programa armado y para las capturas del
     * proyecto.</p>
     */
    public void cargarSolucion() {
        new Solucionador(nivel).resolver().ifPresent(solucion -> {
            editor.cargar(Programas.desdeAcciones(solucion.acciones()));
            prepararIntento();
        });
    }

    /**
     * Prepara el nivel con la solucion optima y muestra el resultado.
     *
     * <p>Se usa para revisar la pantalla de fin de nivel sin jugar a mano y para las capturas
     * automaticas del proyecto.</p>
     */
    public void demostrarVictoria() {
        new Solucionador(nivel).resolver().ifPresent(solucion -> {
            editor.cargar(Programas.desdeAcciones(solucion.acciones()));
            prepararIntento();
            while (interprete.estado() == Estado.EN_CURSO) {
                interprete.paso();
            }
            actualizarVista();
            if (interprete.estado() == Estado.EXITO) {
                mostrarResultado();
            }
        });
    }

    /**
     * Devuelve el nombre de la pantalla.
     *
     * @return el texto que se muestra en la barra de la ventana
     */
    @Override
    public String nombre() {
        return "Nivel " + nivel.id();
    }
}
