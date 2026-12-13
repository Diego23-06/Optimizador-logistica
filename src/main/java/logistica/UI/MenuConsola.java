package logistica.UI;

import java.io.IOException;
import java.util.Optional;
import java.util.Scanner;

import logistica.algoritmos.BFS;
import logistica.algoritmos.DFS;
import logistica.algoritmos.Kruskal;
import logistica.estructuras.Lista;
import logistica.IO.CargarGrafo;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.ListaAdyacencia;
import logistica.modelo.Nodo;

public class MenuConsola {

    private final Scanner sc = new Scanner(System.in);
    private Grafo grafo = null;

    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu();

            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un número válido.");
                continue;
            }

            if (opcion != 1 && opcion != 0 && grafo == null) {
                System.out.println("Primero debe cargar los archivos CSV (Opción 1).");
                continue;
            }

            switch (opcion) {
                case 1 -> cargarRed();
                case 2 -> mostrarResumen();
                case 3 -> rutaMenosParadas();
                case 4 -> analisisDFS();
                case 5 -> redTroncal();
                case 0 -> System.out.println("Cerrando aplicación...");
                default -> System.out.println("Opción no válida.");
            }
        }
        sc.close();
    }

    private void mostrarMenu() {
        System.out.println("\n================================================");
        System.out.println("     OPTIMIZADOR DE RED LOGÍSTICA - CONSOLA     ");
        System.out.println("================================================");
        System.out.println("1. Cargar red desde CSV (nodos.csv y aristas.csv)");
        System.out.println("2. Ver resumen de nodos y aristas activas");
        System.out.println("3. Ruta con menos paradas (BFS)");
        System.out.println("4. Análisis de conectividad, aislados y ciclos (DFS)");
        System.out.println("5. Calcular Red Troncal Óptima (Kruskal - MST)");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private void cargarRed() {
        System.out.print("Ruta de nodos.csv [Enter = data/nodos.csv]: ");
        String rutaNodos = sc.nextLine().trim();
        if (rutaNodos.isEmpty()) rutaNodos = "data/nodos.csv";

        System.out.print("Ruta de aristas.csv [Enter = data/aristas.csv]: ");
        String rutaAristas = sc.nextLine().trim();
        if (rutaAristas.isEmpty()) rutaAristas = "data/aristas.csv";

        Grafo nuevo = new ListaAdyacencia();
        try {
            CargarGrafo.cargar(nuevo, new String[]{rutaNodos, rutaAristas});
            grafo = nuevo;   // solo se reemplaza si la carga fue exitosa
            System.out.println("Red cargada: " + nuevo.nodos().tamano() + " nodos, "
                    + nuevo.aristas().tamano() + " aristas activas.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error al cargar: " + e.getMessage());
        }
    }

    private void mostrarResumen() {
        System.out.println("\n--- NODOS REGISTRADOS ---");
        for (Nodo n : grafo.nodos()) {
            System.out.printf("ID: %s | Nombre: %s | Tipo: %s%n", n.id(), n.nombre(), n.tipo());
        }
        System.out.println("\n--- ARISTAS ACTIVAS ---");
        for (Arista a : grafo.aristas()) {
            System.out.printf("%s -> %s | Costo: %.2f | Capacidad: %.2f%n",
                    a.origen(), a.destino(), a.costo(), a.capacidad());
        }
    }

    private void rutaMenosParadas() {
        System.out.print("ID de origen: ");
        String origen = sc.nextLine().trim();
        System.out.print("ID de destino: ");
        String destino = sc.nextLine().trim();

        if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
            System.out.println("Error: Uno o ambos nodos no existen en el grafo.");
            return;
        }

        Optional<Lista<String>> ruta = BFS.rutaMenosParadas(grafo, origen, destino);
        if (ruta.isEmpty()) {
            System.out.println("No existe ruta entre " + origen + " y " + destino + ".");
        } else {
            System.out.print("Ruta con menos paradas (" + (ruta.get().tamano() - 1) + " tramos): ");
            imprimirLista(ruta.get(), " -> ");
        }
    }

    private void analisisDFS() {
        System.out.print("ID de nodo origen para DFS: ");
        String origen = sc.nextLine().trim();
        if (grafo.nodo(origen) == null) {
            System.out.println("Error: El nodo origen no existe.");
            return;
        }

        System.out.print("Alcanzables desde " + origen + ": ");
        imprimirLista(DFS.alcanzables(grafo, origen), ", ");

        System.out.print("Inalcanzables desde " + origen + ": ");
        imprimirLista(DFS.inalcanzables(grafo, origen), ", ");

        System.out.print("Nodos aislados en toda la red: ");
        imprimirLista(DFS.aislados(grafo), ", ");

        Lista<Lista<String>> comps = DFS.componentes(grafo);
        System.out.println("Componentes conexas totales: " + comps.tamano());
        for (int i = 0; i < comps.tamano(); i++) {
            System.out.print("  Componente " + (i + 1) + ": ");
            imprimirLista(comps.obtener(i), ", ");
        }

        Optional<Lista<String>> ciclo = DFS.buscarCiclo(grafo);
        if (ciclo.isPresent()) {
            System.out.print("Ciclo dirigido detectado: ");
            imprimirLista(ciclo.get(), " -> ");
        } else {
            System.out.println("No se detectaron ciclos dirigidos.");
        }
    }

    private void redTroncal() {
        Kruskal.ResultadoMST res = Kruskal.calcularRedTroncal(grafo);
        System.out.println("\n--- RED TRONCAL ÓPTIMA (KRUSKAL - MST) ---");
        System.out.println("Bodegas y centros evaluados: " + res.nodosTroncal());
        for (Arista a : res.aristas()) {
            System.out.printf("Tramo: %s <---> %s | Costo: %.2f | Capacidad: %.2f%n",
                    a.origen(), a.destino(), a.costo(), a.capacidad());
        }
        System.out.printf("Costo total mínimo: %.2f%n", res.costoTotal());
        if (res.esBosque()) {
            System.out.println("AVISO: No se pudieron conectar todos los nodos. El resultado es un BOSQUE ("
                    + res.componentes() + " componentes) y no un árbol.");
        } else {
            System.out.println("ESTADO: Árbol de expansión mínima completo.");
        }
    }

    private static void imprimirLista(Lista<String> lista, String separador) {
        if (lista.tamano() == 0) {
            System.out.println("(ninguno)");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.tamano(); i++) {
            if (i > 0) sb.append(separador);
            sb.append(lista.obtener(i));
        }
        System.out.println(sb);
    }
}