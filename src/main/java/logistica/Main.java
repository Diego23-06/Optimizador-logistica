package logistica;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;
import java.util.Scanner;
import logistica.algoritmos.BFS;
import logistica.algoritmos.DFS;
import logistica.algoritmos.Kruskal;
import logistica.estructuras.Lista;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        // NOTA: Cuando Persona 1 suba su implementación de Grafo (ej. GrafoLista), instánciala aquí:
        Grafo grafo = null;
        int opcion = -1;

        while (opcion != 0) {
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
                case 1 -> {
                    System.out.print("Ruta de nodos.csv [Enter = datos/nodos.csv]: ");
                    String rutaNodos = sc.nextLine().trim();
                    if (rutaNodos.isEmpty()) rutaNodos = "datos/nodos.csv";

                    System.out.print("Ruta de aristas.csv [Enter = datos/aristas.csv]: ");
                    String rutaAristas = sc.nextLine().trim();
                    if (rutaAristas.isEmpty()) rutaAristas = "datos/aristas.csv";

                    // Aquí llamas al cargador de Persona 1 cuando esté listo
                    System.out.println("Conectar aquí el cargador CSV de Persona 1 con: " + rutaNodos + " y " + rutaAristas);
                }
                case 2 -> {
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
                case 3 -> {
                    System.out.print("ID de bodega central (origen): ");
                    String origen = sc.nextLine().trim();
                    System.out.print("ID de punto de entrega (destino): ");
                    String destino = sc.nextLine().trim();

                    if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
                        System.out.println("Error: Uno o ambos nodos no existen en el grafo.");
                        break;
                    }

                    Optional<Lista<String>> ruta = BFS.rutaMenosParadas(grafo, origen, destino);
                    if (ruta.isEmpty()) {
                        System.out.println("No existe ruta entre " + origen + " y " + destino + ".");
                    } else {
                        System.out.print("Ruta con menos paradas (" + (ruta.get().tamano() - 1) + " tramos): ");
                        imprimirLista(ruta.get(), " -> ");
                    }
                }
                case 4 -> {
                    System.out.print("ID de nodo origen para DFS: ");
                    String origen = sc.nextLine().trim();
                    if (grafo.nodo(origen) == null) {
                        System.out.println("Error: El nodo origen no existe.");
                        break;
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
                case 5 -> {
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
                case 0 -> System.out.println("Cerrando aplicación...");
                default -> System.out.println("Opción no válida.");
            }
        }
        sc.close();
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
