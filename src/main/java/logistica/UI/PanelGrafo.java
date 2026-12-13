package logistica.UI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import logistica.estructuras.Lista;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

public class PanelGrafo extends JPanel {

    private static final int RADIO = 18;
    private static final int MAX_NODOS = 60;
    private static final Color COLOR_NODO = new Color(70, 130, 200);
    private static final Color COLOR_ARISTA = new Color(120, 120, 120);
    private static final Color COLOR_RESALTE = new Color(220, 50, 50);

    private Grafo grafo = null;
    private Lista<String> ruta = null;          // ruta resaltada (BFS)
    private Iterable<Arista> troncal = null;    // aristas resaltadas (MST)

    private String[] ids;
    private double[] fx, fy;    // posición como fracción del panel (0..1): sobrevive a redimensionar
    private double[] xs, ys;    // posición en píxeles, calculada en cada repintado
    private int arrastrado = -1;

    public PanelGrafo() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 350));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                arrastrado = nodoEn(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (arrastrado < 0 || getWidth() == 0 || getHeight() == 0) return;
                fx[arrastrado] = limitar(e.getX() / (double) getWidth());
                fy[arrastrado] = limitar(e.getY() / (double) getHeight());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                arrastrado = -1;
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    // ---------- API pública ----------

    public void setGrafo(Grafo g) {
        this.grafo = g;
        inicializarPosiciones();
        limpiarResaltado();
    }

    public void resaltarRuta(Lista<String> r) {
        this.ruta = r;
        this.troncal = null;
        repaint();
    }

    public void resaltarTroncal(Iterable<Arista> t) {
        this.troncal = t;
        this.ruta = null;
        repaint();
    }

    public void limpiarResaltado() {
        this.ruta = null;
        this.troncal = null;
        repaint();
    }

    // ---------- Posiciones ----------

    /** Distribución inicial en círculo (como fracciones del tamaño del panel). */
    private void inicializarPosiciones() {
        if (grafo == null) {
            ids = null;
            return;
        }
        int n = grafo.nodos().tamano();
        ids = new String[n];
        fx = new double[n];
        fy = new double[n];
        xs = new double[n];
        ys = new double[n];
        int i = 0;
        for (Nodo nd : grafo.nodos()) {
            double ang = 2 * Math.PI * i / n - Math.PI / 2;
            ids[i] = nd.id();
            fx[i] = 0.5 + 0.36 * Math.cos(ang);
            fy[i] = 0.5 + 0.36 * Math.sin(ang);
            i++;
        }
    }

    private int nodoEn(int x, int y) {
        if (ids == null) return -1;
        for (int i = 0; i < ids.length; i++) {
            if (Math.hypot(x - xs[i], y - ys[i]) <= RADIO) return i;
        }
        return -1;
    }

    private static double limitar(double v) {
        return Math.max(0.03, Math.min(0.97, v));
    }

    private int indice(String id) {
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(id)) return i;
        }
        return -1;
    }

    // ---------- Dibujo ----------

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (grafo == null) {
            mensaje(g, "Cargue una red para visualizarla");
            return;
        }
        int n = grafo.nodos().tamano();
        if (n == 0) {
            mensaje(g, "La red no tiene nodos");
            return;
        }
        if (n > MAX_NODOS) {
            mensaje(g, "Red demasiado grande para dibujarla (" + n + " nodos)");
            return;
        }
        if (ids == null || ids.length != n) {
            inicializarPosiciones();
        }

        for (int i = 0; i < n; i++) {
            xs[i] = fx[i] * getWidth();
            ys[i] = fy[i] * getHeight();
        }

        for (Arista a : grafo.aristas()) {
            if (a.origen().equals(a.destino())) {
                dibujarLazo(g, a);
                continue;
            }
            Arista inv = inversa(a);
            if (inv != null && inv.costo() == a.costo()) {
                // Conexión no dirigida (ida y vuelta con el mismo costo): se dibuja una sola vez
                if (indice(a.origen()) < indice(a.destino())) {
                    dibujarNoDirigida(g, a);
                }
            } else {
                dibujarDirigida(g, a);
            }
        }
        for (int i = 0; i < n; i++) {
            dibujarNodo(g, i);
        }
    }

    /** Arista en sentido contrario (destino -> origen), o null si no existe. */
    private Arista inversa(Arista a) {
        for (Arista b : grafo.aristas()) {
            if (b.origen().equals(a.destino()) && b.destino().equals(a.origen())) return b;
        }
        return null;
    }

    private void estilo(Graphics2D g, boolean resaltada) {
        g.setColor(resaltada ? COLOR_RESALTE : COLOR_ARISTA);
        g.setStroke(new BasicStroke(resaltada ? 3f : 1.5f));
    }

    private void dibujarNoDirigida(Graphics2D g, Arista a) {
        int i = indice(a.origen()), j = indice(a.destino());
        if (i < 0 || j < 0) return;

        boolean resaltada = enRuta(a.origen(), a.destino()) || enRuta(a.destino(), a.origen())
                || enTroncal(a);
        estilo(g, resaltada);

        double dx = xs[j] - xs[i], dy = ys[j] - ys[i];
        double len = Math.hypot(dx, dy);
        if (len == 0) return;
        double ux = dx / len, uy = dy / len;
        g.drawLine((int) (xs[i] + ux * RADIO), (int) (ys[i] + uy * RADIO),
                (int) (xs[j] - ux * RADIO), (int) (ys[j] - uy * RADIO));
        etiqueta(g, (xs[i] + xs[j]) / 2, (ys[i] + ys[j]) / 2, fmt(a.costo()));
    }

    private void dibujarDirigida(Graphics2D g, Arista a) {
        int i = indice(a.origen()), j = indice(a.destino());
        if (i < 0 || j < 0) return;

        boolean resaltada = enRuta(a.origen(), a.destino()) || enTroncal(a);
        estilo(g, resaltada);

        double dx = xs[j] - xs[i], dy = ys[j] - ys[i];
        double len = Math.hypot(dx, dy);
        if (len == 0) return;
        double ux = dx / len, uy = dy / len;
        // desplazamiento lateral: separa la ida de la vuelta cuando los costos difieren
        double px = -uy * 7, py = ux * 7;

        double x1 = xs[i] + px + ux * RADIO, y1 = ys[i] + py + uy * RADIO;
        double x2 = xs[j] + px - ux * RADIO, y2 = ys[j] + py - uy * RADIO;

        g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        flecha(g, x1, y1, x2, y2);
        etiqueta(g, (x1 + x2) / 2 + px * 1.2, (y1 + y2) / 2 + py * 1.2, fmt(a.costo()));
    }

    /** Lazo: circulito junto al nodo, hacia afuera del centro del panel. */
    private void dibujarLazo(Graphics2D g, Arista a) {
        int i = indice(a.origen());
        if (i < 0) return;

        boolean resaltada = enRuta(a.origen(), a.destino()) || enTroncal(a);
        estilo(g, resaltada);

        double dx = xs[i] - getWidth() / 2.0, dy = ys[i] - getHeight() / 2.0;
        double len = Math.hypot(dx, dy);
        if (len == 0) { dx = 0; dy = -1; len = 1; }
        double ux = dx / len, uy = dy / len;
        int d = 22;
        double lx = xs[i] + ux * (RADIO + d / 2.0 - 3);
        double ly = ys[i] + uy * (RADIO + d / 2.0 - 3);
        g.drawOval((int) (lx - d / 2.0), (int) (ly - d / 2.0), d, d);
        etiqueta(g, xs[i] + ux * (RADIO + d + 8), ys[i] + uy * (RADIO + d + 8), fmt(a.costo()));
    }

    private void flecha(Graphics2D g, double x1, double y1, double x2, double y2) {
        double ang = Math.atan2(y2 - y1, x2 - x1);
        int t = 10;
        Polygon p = new Polygon();
        p.addPoint((int) x2, (int) y2);
        p.addPoint((int) (x2 - t * Math.cos(ang - Math.PI / 7)), (int) (y2 - t * Math.sin(ang - Math.PI / 7)));
        p.addPoint((int) (x2 - t * Math.cos(ang + Math.PI / 7)), (int) (y2 - t * Math.sin(ang + Math.PI / 7)));
        g.fillPolygon(p);
    }

    private void etiqueta(Graphics2D g, double x, double y, String texto) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(texto);
        g.setColor(new Color(255, 255, 255, 210));
        g.fillRect((int) x - w / 2 - 1, (int) y - fm.getHeight() / 2, w + 2, fm.getHeight());
        g.setColor(Color.DARK_GRAY);
        g.drawString(texto, (int) x - w / 2, (int) y + fm.getAscent() / 2 - 1);
    }

    private void dibujarNodo(Graphics2D g, int i) {
        boolean enRuta = ruta != null && contiene(ruta, ids[i]);
        g.setColor(enRuta ? COLOR_RESALTE : COLOR_NODO);
        g.fillOval((int) xs[i] - RADIO, (int) ys[i] - RADIO, 2 * RADIO, 2 * RADIO);
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(ids[i], (int) xs[i] - fm.stringWidth(ids[i]) / 2, (int) ys[i] + fm.getAscent() / 2 - 1);
    }

    private void mensaje(Graphics2D g, String texto) {
        g.setColor(Color.GRAY);
        g.drawString(texto, 20, 30);
    }

    // ---------- Utilidades ----------

    private boolean enRuta(String origen, String destino) {
        if (ruta == null) return false;
        for (int k = 0; k + 1 < ruta.tamano(); k++) {
            if (ruta.obtener(k).equals(origen) && ruta.obtener(k + 1).equals(destino)) return true;
        }
        return false;
    }

    /** El MST se calcula sin dirección, así que se compara en ambos sentidos. */
    private boolean enTroncal(Arista a) {
        if (troncal == null) return false;
        for (Arista t : troncal) {
            boolean mismo = t.origen().equals(a.origen()) && t.destino().equals(a.destino());
            boolean inverso = t.origen().equals(a.destino()) && t.destino().equals(a.origen());
            if (mismo || inverso) return true;
        }
        return false;
    }

    private static boolean contiene(Lista<String> lista, String id) {
        for (String s : lista) {
            if (s.equals(id)) return true;
        }
        return false;
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.1f", v);
    }
}