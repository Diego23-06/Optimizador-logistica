package logistica.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

public class LectorCSV {

    private static final String SEPARADOR = ",";

    public static void cargar(String rutaNodos, String rutaAristas, Grafo grafo) throws IOException {
        leerNodos(rutaNodos, grafo);
        leerAristas(rutaAristas, grafo);
    }

    private static void leerNodos(String ruta, Grafo grafo) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(ruta), StandardCharsets.UTF_8)) {
            String linea;
            int numLinea = 0;
            while ((linea = br.readLine()) != null) {
                numLinea++;
                if (omitir(linea, numLinea))
                    continue;

                String[] c = linea.split(SEPARADOR, -1);
                if (c.length < 3) {
                    throw new IllegalArgumentException(
                            "nodos.csv línea " + numLinea + ": se esperaban 3 columnas (id_nodo, nombre, tipo)");
                }

                String id = c[0].trim();
                String nombre = c[1].trim();
                String tipo = c[2].trim().toLowerCase();

                if (id.isEmpty()) {
                    throw new IllegalArgumentException("nodos.csv línea " + numLinea + ": id vacío");
                }
                if (tipo.isEmpty()) {
                    throw new IllegalArgumentException("nodos.csv línea " + numLinea + ": tipo vacío");
                }
                if (grafo.nodo(id) != null) {
                    throw new IllegalArgumentException(
                            "nodos.csv línea " + numLinea + ": nodo duplicado '" + id + "'");
                }

                grafo.agregarNodo(new Nodo(id, nombre, tipo));
            }
        }
    }

    private static void leerAristas(String ruta, Grafo grafo) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(ruta), StandardCharsets.UTF_8)) {
            String linea;
            int numLinea = 0;
            while ((linea = br.readLine()) != null) {
                numLinea++;
                if (omitir(linea, numLinea))
                    continue;

                String[] c = linea.split(SEPARADOR, -1);
                if (c.length < 4) {
                    throw new IllegalArgumentException(
                            "aristas.csv línea " + numLinea
                                    + ": se esperaban al menos 4 columnas (origen, destino, costo, capacidad)");
                }

                String origen = c[0].trim();
                String destino = c[1].trim();

                if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
                    throw new IllegalArgumentException(
                            "aristas.csv línea " + numLinea + ": nodo inexistente (" + origen + " -> " + destino + ")");
                }

                double costo, capacidad;
                try {
                    costo = Double.parseDouble(c[2].trim());
                    capacidad = Double.parseDouble(c[3].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "aristas.csv línea " + numLinea + ": costo o capacidad no numéricos");
                }
                if (costo < 0 || capacidad < 0) {
                    throw new IllegalArgumentException(
                            "aristas.csv línea " + numLinea + ": costo y capacidad deben ser >= 0");
                }

                boolean activa = c.length < 5 || c[4].trim().isEmpty() || Boolean.parseBoolean(c[4].trim());

                grafo.agregarArista(new Arista(origen, destino, costo, capacidad, activa));
            }
        }
    }

    private static boolean omitir(String linea, int numLinea) {
        String t = linea.trim();
        return numLinea == 1 || t.isEmpty() || t.startsWith("#");
    }
}