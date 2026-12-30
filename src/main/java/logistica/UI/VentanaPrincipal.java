package logistica.UI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import logistica.IO.CargarGrafo;
import logistica.algoritmos.BFS;
import logistica.algoritmos.DFS;
import logistica.algoritmos.Dijkstra;
import logistica.algoritmos.ResultadoRuta;
import logistica.algoritmos.FilaRegreso;
import logistica.algoritmos.Kruskal;
import logistica.estructuras.Lista;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.ListaAdyacencia;
import logistica.modelo.MatrizAdyacencia;
import logistica.modelo.Nodo;
import logistica.algoritmos.Prim;

public class VentanaPrincipal extends JFrame {

    private Grafo grafo = null;
    private Grafo grafoMatriz = null;

    private final JLabel estado = new JLabel("Sin red cargada");
    private final JTextField campoOrigen = new JTextField(10);
    private final JTextField campoDestino = new JTextField(10);
    private final JTextArea salida = new JTextArea();
    private final PanelGrafo panelGrafo = new PanelGrafo();

    private final JButton btnLista = new JButton("Ver lista de adyacencia");
    private final JButton btnMatriz = new JButton("Ver matriz de adyacencia");
    private final JButton btnResumen = new JButton("Ver resumen");
    private final JButton btnBFS = new JButton("Ruta con menos paradas (BFS)");
    private final JButton btnDijkstra = new JButton("Ruta más corta (Dijkstra)");
    private final JButton btnDFS = new JButton("Conectividad y ciclos (DFS)");
    private final JButton btnKruskal = new JButton("Red troncal (Kruskal)");
    private final JButton btnPrim = new JButton("Red troncal (Prim)");

    public VentanaPrincipal() {
        super("Optimizador de Red Logística");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(panelSuperior(), BorderLayout.NORTH);

        // Contenedor lateral: mantiene los controles pegados arriba con altura natural
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setPreferredSize(new Dimension(260, 0));
        lateral.add(panelLateral(), BorderLayout.NORTH);
        add(lateral, BorderLayout.WEST);

        // Centro: gráfico arriba, resultados en texto abajo
        salida.setEditable(false);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JSplitPane centro = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelGrafo, new JScrollPane(salida));
        centro.setResizeWeight(0.65);
        add(centro, BorderLayout.CENTER);

        habilitarAnalisis(false);
        setSize(1000, 720);
        setLocationRelativeTo(null);
    }

    // ---------- Construcción de la interfaz ----------

    private JPanel panelSuperior() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        JButton cargar = new JButton("Cargar red (CSV o JSON)...");
        cargar.addActionListener(e -> cargarRed());
        p.add(cargar, BorderLayout.WEST);
        p.add(estado, BorderLayout.CENTER);
        return p;
    }

    private JPanel panelLateral() {
        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 0));

        p.add(new JLabel("ID de origen:"));
        p.add(campoOrigen);
        p.add(new JLabel("ID de destino (BFS y Dijkstra):"));
        p.add(campoDestino);

        btnLista.addActionListener(e -> {
            panelGrafo.limpiarResaltado();
            salida.setText(grafo.toString());
        });
        btnMatriz.addActionListener(e -> {
            panelGrafo.limpiarResaltado();
            salida.setText(grafoMatriz.toString());
        });
        btnResumen.addActionListener(e -> mostrarResumen());
        btnBFS.addActionListener(e -> rutaMenosParadas());
        btnDijkstra.addActionListener(e -> rutaMasCorta());
        btnDFS.addActionListener(e -> analisisDFS());
        btnKruskal.addActionListener(e -> redTroncal());
        btnPrim.addActionListener(e -> redTroncalPrim());

        p.add(btnLista);
        p.add(btnMatriz);
        p.add(btnResumen);
        p.add(btnBFS);
        p.add(btnDijkstra);
        p.add(btnDFS);
        p.add(btnKruskal);
        p.add(btnPrim);
        return p;
    }

    private void habilitarAnalisis(boolean si) {
        btnLista.setEnabled(si);
        btnMatriz.setEnabled(si);
        btnResumen.setEnabled(si);
        btnBFS.setEnabled(si);
        btnDijkstra.setEnabled(si);
        btnDFS.setEnabled(si);
        btnKruskal.setEnabled(si);
        btnPrim.setEnabled(si);
    }

    // ---------- Acciones ----------

    private void cargarRed() {
        File archivo1 = elegirArchivo("1/2 - Seleccione el archivo de NODOS (nodos.csv) o un .json",
                new FileNameExtensionFilter("CSV o JSON", "csv", "json"));
        if (archivo1 == null)
            return;

        String[] rutas;
        String descripcion;
        if (archivo1.getName().toLowerCase().endsWith(".json")) {
            rutas = new String[] { archivo1.getPath() };
            descripcion = archivo1.getName();
        } else {
            if (archivo1.getName().toLowerCase().contains("arista")) {
                int r = JOptionPane.showConfirmDialog(this,
                        "El archivo \"" + archivo1.getName() + "\" parece de aristas, no de nodos.\n"
                                + "¿Desea continuar de todos modos?",
                        "Posible archivo equivocado",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (r != JOptionPane.YES_OPTION)
                    return;
            }

            File archivo2 = elegirArchivo("2/2 - Nodos: " + archivo1.getName()
                    + " | Seleccione ahora el de ARISTAS (aristas.csv)",
                    new FileNameExtensionFilter("CSV", "csv"));
            if (archivo2 == null)
                return;
            if (archivo2.equals(archivo1)) {
                aviso("Eligió el mismo archivo para nodos y aristas.");
                return;
            }
            rutas = new String[] { archivo1.getPath(), archivo2.getPath() };
            descripcion = archivo1.getName() + " + " + archivo2.getName();
        }

        Grafo nuevo = new ListaAdyacencia();
        Grafo nuevaMatriz = new MatrizAdyacencia();
        try {
            CargarGrafo.cargar(nuevo, rutas);
            CargarGrafo.cargar(nuevaMatriz, rutas);
            grafo = nuevo;
            grafoMatriz = nuevaMatriz;
            panelGrafo.setGrafo(nuevo);
            estado.setText("Red cargada (" + descripcion + "): " + nuevo.nodos().tamano()
                    + " nodos, " + nuevo.aristas().tamano() + " aristas activas");
            habilitarAnalisis(true);
            salida.setText("");
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error al cargar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File elegirArchivo(String titulo, FileNameExtensionFilter filtro) {
        JFileChooser fc = new JFileChooser(new File("data"));
        fc.setDialogTitle(titulo);
        fc.setFileFilter(filtro);
        return fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private void mostrarResumen() {
        panelGrafo.limpiarResaltado();
        StringBuilder sb = new StringBuilder("--- NODOS REGISTRADOS ---\n");
        for (Nodo n : grafo.nodos()) {
            sb.append(String.format("ID: %s | Nombre: %s | Tipo: %s%n", n.id(), n.nombre(), n.tipo()));
        }
        sb.append("\n--- ARISTAS ACTIVAS ---\n");
        for (Arista a : grafo.aristas()) {
            sb.append(String.format("%s -> %s | Costo: %.2f | Capacidad: %.2f%n",
                    a.origen(), a.destino(), a.costo(), a.capacidad()));
        }
        salida.setText(sb.toString());
    }

    private void rutaMenosParadas() {
        String origen = campoOrigen.getText().trim();
        String destino = campoDestino.getText().trim();
        if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
            aviso("Uno o ambos nodos no existen en el grafo.");
            return;
        }

        Optional<Lista<String>> ruta = BFS.rutaMenosParadas(grafo, origen, destino);
        if (ruta.isEmpty()) {
            salida.setText("No existe ruta entre " + origen + " y " + destino + ".");
            panelGrafo.limpiarResaltado();
        } else {
            salida.setText("Ruta con menos paradas (" + (ruta.get().tamano() - 1) + " paradas):\n"
                    + unir(ruta.get(), " -> "));
            panelGrafo.resaltarRuta(ruta.get());
        }
        salida.append(tabla("BFS", BFS.tablaRegreso(grafo, origen)));
        salida.append("\n");
        salida.append(BFS.matrizRecorrido(grafo, origen));
    }

    private void rutaMasCorta() {
        String origen = campoOrigen.getText().trim();
        String destino = campoDestino.getText().trim();
        if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
            aviso("Uno o ambos nodos no existen en el grafo.");
            return;
        }
        try {
            Optional<ResultadoRuta> ruta = Dijkstra.rutaMasCorta(grafo, origen, destino);
            if (ruta.isEmpty()) {
                salida.setText("No existe ruta entre " + origen + " y " + destino + ".");
                panelGrafo.limpiarResaltado();
            } else {
                salida.setText(String.format("Ruta de menor costo (costo total %.2f):%n%s",
                        ruta.get().costo(), unir(ruta.get().camino(), " -> ")));
                panelGrafo.resaltarRuta(ruta.get().camino());
            }
            salida.append(tabla("Dijkstra", Dijkstra.tablaRegreso(grafo, origen)));
            salida.append("\n");
            salida.append(Dijkstra.matrizRecorrido(grafo, origen));
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void analisisDFS() {
        String origen = campoOrigen.getText().trim();
        if (grafo.nodo(origen) == null) {
            aviso("El nodo origen no existe.");
            return;
        }
        panelGrafo.limpiarResaltado();

        StringBuilder sb = new StringBuilder();
        sb.append("Alcanzables desde ").append(origen).append(": ")
                .append(unir(DFS.alcanzables(grafo, origen), ", ")).append("\n");
        sb.append("Inalcanzables desde ").append(origen).append(": ")
                .append(unir(DFS.inalcanzables(grafo, origen), ", ")).append("\n");
        sb.append("Nodos aislados en toda la red: ")
                .append(unir(DFS.aislados(grafo), ", ")).append("\n\n");

        Lista<Lista<String>> comps = DFS.componentes(grafo);
        sb.append("Componentes conexas totales: ").append(comps.tamano()).append("\n");
        for (int i = 0; i < comps.tamano(); i++) {
            sb.append("  Componente ").append(i + 1).append(": ")
                    .append(unir(comps.obtener(i), ", ")).append("\n");
        }

        Optional<Lista<String>> ciclo = DFS.buscarCiclo(grafo);
        sb.append("\n");
        if (ciclo.isPresent()) {
            sb.append("Ciclo dirigido detectado: ").append(unir(ciclo.get(), " -> "));
        } else {
            sb.append("No se detectaron ciclos dirigidos.");
        }
        sb.append("\n").append(tabla("DFS", DFS.tablaRegreso(grafo, origen)));
        sb.append("\n").append(DFS.matrizRecorrido(grafo, origen));
        salida.setText(sb.toString());
    }

    private void redTroncal() {
        mostrarMST(Kruskal.calcularRedTroncal(grafo));
    }

    private void redTroncalPrim() {
        mostrarMST(Prim.calcularMST(grafo));
    }

    private void mostrarMST(Kruskal.ResultadoMST res) {
        StringBuilder sb = new StringBuilder("--- RED TRONCAL ÓPTIMA ("
                + res.algoritmo().toUpperCase() + " - MST) ---\n");
        sb.append("Nodos evaluados: ").append(res.nodosEvaluados()).append("\n");
        for (Arista a : res.aristas()) {
            sb.append(String.format("Tramo: %s <---> %s | Costo: %.2f | Capacidad: %.2f%n",
                    a.origen(), a.destino(), a.costo(), a.capacidad()));
        }
        sb.append(String.format("Costo total mínimo: %.2f%n", res.costoTotal()));
        if (res.esBosque()) {
            sb.append("AVISO: No se pudieron conectar todos los nodos. El resultado es un BOSQUE (")
                    .append(res.componentes()).append(" componentes) y no un árbol.");
        } else {
            sb.append("ESTADO: Árbol de expansión mínima completo.");
        }
        salida.setText(sb.toString());
        panelGrafo.resaltarTroncal(res.aristas());
    }

    // ---------- Utilidades ----------

    private static String tabla(String algoritmo, Lista<FilaRegreso> filas) {
        StringBuilder sb = new StringBuilder("\n\n--- TABLA DE REGRESIÓN (" + algoritmo + ") ---\n");
        sb.append(String.format("%-8s %-9s %10s %10s   %s%n",
                "Nodo", "Viene de", "Peso", "Total", "Camino de regreso"));
        for (FilaRegreso f : filas) {
            sb.append(String.format("%-8s %-9s %10.2f %10.2f   %s%n",
                    f.nodo(), f.vieneDe(), f.pesoTramo(), f.pesoTotal(), f.camino()));
        }
        return sb.toString();
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private static String unir(Lista<String> lista, String separador) {
        if (lista.tamano() == 0)
            return "(ninguno)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.tamano(); i++) {
            if (i > 0)
                sb.append(separador);
            sb.append(lista.obtener(i));
        }
        return sb.toString();
    }
}