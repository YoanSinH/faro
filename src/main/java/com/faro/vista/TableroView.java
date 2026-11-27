package com.faro.vista;

import com.faro.modelo.Direccion;
import com.faro.modelo.Posicion;
import com.faro.modelo.Tablero;
import com.faro.modelo.TipoCelda;
import com.faro.motor.Contexto;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Set;

/**
 * Dibuja el tablero de un nivel.
 *
 * <p>Es un lienzo que se redibuja completo en cada paso: son pocas celdas y el costo es
 * despreciable al lado de la claridad de tener una sola funcion de dibujo.</p>
 */
public final class TableroView extends Canvas {

    private static final Color FONDO = Color.web("#08121c");
    private static final Color TIERRA = Color.web("#16293b");
    private static final Color AGUA = Color.web("#08131e");
    private static final Color ROCA = Color.web("#243a4f");
    private static final Color LINEA = Color.web("#1e3448");
    private static final Color NIEBLA = Color.web("#060e16");
    private static final Color AMBAR = Color.web("#f0a93b");
    private static final Color TEAL = Color.web("#35c3b0");

    private final Tablero tablero;
    private final int filas;
    private final int columnas;
    private final double celda;

    private Set<Posicion> visibles;
    private Posicion farero;
    private Direccion direccion;
    private Set<Posicion> encendidos;

    /**
     * Crea el lienzo para un tablero.
     *
     * @param tablero escenario del nivel
     * @param lado    lado en pixeles que ocupa el dibujo
     */
    public TableroView(Tablero tablero, double lado) {
        this.tablero = tablero;
        this.filas = tablero.filas();
        this.columnas = tablero.columnas();
        this.celda = Math.floor(lado / Math.max(filas, columnas));
        setWidth(celda * columnas);
        setHeight(celda * filas);
    }

    /**
     * Actualiza el estado que se dibuja y repinta.
     *
     * @param contexto  estado actual de la partida
     * @param visibles celdas que el jugador puede ver
     */
    public void actualizar(Contexto contexto, Set<Posicion> visibles) {
        this.visibles = visibles;
        this.farero = contexto.posicion();
        this.direccion = contexto.direccion();
        this.encendidos = contexto.farosEncendidos();
        dibujar();
    }

    /**
     * Dibuja todas las celdas, el farero y los faros.
     */
    private void dibujar() {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setFill(FONDO);
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Posicion p = new Posicion(f, c);
                double x = c * celda;
                double y = f * celda;
                boolean vista = visibles != null && visibles.contains(p);
                if (!vista) {
                    dibujarNiebla(g, x, y);
                    continue;
                }
                dibujarCelda(g, p, x, y);
            }
        }
        if (farero != null) {
            dibujarFarero(g);
        }
    }

    /**
     * Dibuja el terreno de una celda visible.
     *
     * @param g contexto grafico
     * @param p posicion de la celda
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    private void dibujarCelda(GraphicsContext g, Posicion p, double x, double y) {
        TipoCelda tipo = tablero.tipo(p);
        double m = 1.5;
        switch (tipo) {
            case AGUA -> {
                g.setFill(AGUA);
                g.fillRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
                g.setStroke(Color.web("#1d4258"));
                g.setLineWidth(1.2);
                for (int i = 0; i < 2; i++) {
                    double yy = y + celda * (0.4 + 0.26 * i);
                    g.strokeLine(x + celda * 0.25, yy, x + celda * 0.75, yy);
                }
            }
            case ROCA -> {
                g.setFill(TIERRA);
                g.fillRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
                g.setFill(ROCA);
                g.fillPolygon(new double[]{x + celda * 0.22, x + celda * 0.5, x + celda * 0.78},
                        new double[]{y + celda * 0.78, y + celda * 0.26, y + celda * 0.78}, 3);
            }
            case BASE -> {
                g.setFill(TIERRA);
                g.fillRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
                g.setStroke(TEAL);
                g.setLineWidth(1.6);
                g.strokeOval(x + celda * 0.2, y + celda * 0.2, celda * 0.6, celda * 0.6);
                g.setFill(TEAL);
                g.fillOval(x + celda * 0.42, y + celda * 0.42, celda * 0.16, celda * 0.16);
            }
            case FARO -> {
                g.setFill(TIERRA);
                g.fillRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
                boolean encendido = encendidos != null && encendidos.contains(p);
                dibujarFaro(g, x, y, encendido);
            }
            default -> {
                g.setFill(TIERRA);
                g.fillRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
            }
        }
        g.setStroke(LINEA);
        g.setLineWidth(0.8);
        g.strokeRect(x + m, y + m, celda - 2 * m, celda - 2 * m);
    }

    /**
     * Dibuja la torre de un faro, encendida o apagada.
     *
     * @param g         contexto grafico
     * @param x         coordenada horizontal de la celda
     * @param y         coordenada vertical de la celda
     * @param encendido estado del faro
     */
    private void dibujarFaro(GraphicsContext g, double x, double y, boolean encendido) {
        double cx = x + celda / 2;
        if (encendido) {
            RadialGradient halo = new RadialGradient(0, 0, cx, y + celda * 0.42, celda * 0.55,
                    false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#f0a93b", 0.45)), new Stop(1, Color.web("#f0a93b", 0)));
            g.setFill(halo);
            g.fillOval(x - celda * 0.1, y - celda * 0.1, celda * 1.2, celda * 1.2);
        }
        g.setFill(encendido ? Color.web("#7b6438") : Color.web("#55738c"));
        g.fillPolygon(new double[]{cx - celda * 0.14, cx + celda * 0.14, cx + celda * 0.2, cx - celda * 0.2},
                new double[]{y + celda * 0.3, y + celda * 0.3, y + celda * 0.84, y + celda * 0.84}, 4);
        g.setFill(encendido ? AMBAR : Color.web("#9fb8cc"));
        g.fillOval(cx - celda * 0.07, y + celda * 0.18, celda * 0.14, celda * 0.14);
    }

    /**
     * Dibuja la niebla sobre una celda oculta.
     *
     * @param g contexto grafico
     * @param x coordenada horizontal
     * @param y coordenada vertical
     */
    private void dibujarNiebla(GraphicsContext g, double x, double y) {
        g.setFill(NIEBLA);
        g.fillRect(x + 1.5, y + 1.5, celda - 3, celda - 3);
        g.setStroke(Color.web("#101c28"));
        g.setLineWidth(1);
        g.strokeLine(x + celda * 0.2, y + celda * 0.8, x + celda * 0.8, y + celda * 0.2);
        g.strokeLine(x + celda * 0.2, y + celda * 0.4, x + celda * 0.4, y + celda * 0.2);
    }

    /**
     * Dibuja al farero con una flecha que indica hacia donde mira.
     *
     * @param g contexto grafico
     */
    private void dibujarFarero(GraphicsContext g) {
        double x = farero.columna() * celda;
        double y = farero.fila() * celda;
        double lado = celda * 0.52;
        g.setFill(Color.web("#1f5f63"));
        g.fillRoundRect(x + (celda - lado) / 2, y + (celda - lado) / 2, lado, lado, 6, 6);
        g.setStroke(TEAL);
        g.setLineWidth(1.8);
        g.strokeRoundRect(x + (celda - lado) / 2, y + (celda - lado) / 2, lado, lado, 6, 6);

        double cx = x + celda / 2;
        double cy = y + celda / 2;
        g.setFill(Color.web("#bff3ec"));
        g.fillOval(cx - celda * 0.05, cy - celda * 0.05, celda * 0.1, celda * 0.1);

        g.setFill(AMBAR);
        double r = celda * 0.3;
        double[] xs;
        double[] ys;
        switch (direccion) {
            case N -> {
                xs = new double[]{cx, cx - r * 0.45, cx + r * 0.45};
                ys = new double[]{cy - r, cy - r * 0.35, cy - r * 0.35};
            }
            case S -> {
                xs = new double[]{cx, cx - r * 0.45, cx + r * 0.45};
                ys = new double[]{cy + r, cy + r * 0.35, cy + r * 0.35};
            }
            case E -> {
                xs = new double[]{cx + r, cx + r * 0.35, cx + r * 0.35};
                ys = new double[]{cy, cy - r * 0.45, cy + r * 0.45};
            }
            default -> {
                xs = new double[]{cx - r, cx - r * 0.35, cx - r * 0.35};
                ys = new double[]{cy, cy - r * 0.45, cy + r * 0.45};
            }
        }
        g.fillPolygon(xs, ys, 3);
    }

    /**
     * Devuelve el lado de una celda en pixeles.
     *
     * @return el tamano de celda usado en el dibujo
     */
    public double ladoCelda() {
        return celda;
    }

    /**
     * Pinta un texto centrado en una celda, usado por las pruebas de la vista.
     *
     * @param g      contexto grafico
     * @param texto  texto a dibujar
     * @param fila   fila destino
     * @param columna columna destino
     */
    void rotular(GraphicsContext g, String texto, int fila, int columna) {
        g.setFont(Font.font("Helvetica Neue", FontWeight.BOLD, celda * 0.2));
        g.fillText(texto, columna * celda + 4, fila * celda + celda - 4);
    }
}
