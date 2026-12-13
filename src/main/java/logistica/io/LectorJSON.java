package logistica.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

public class LectorJSON {

    public static void cargar(String ruta, Grafo grafo) throws IOException {
        JsonObject raiz;
        try (BufferedReader br = Files.newBufferedReader(Paths.get(ruta), StandardCharsets.UTF_8)) {
            raiz = JsonParser.parseReader(br).getAsJsonObject();
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("El JSON debe ser un objeto con 'nodos' y 'aristas'");
        }

        if (!raiz.has("nodos") || !raiz.has("aristas")) {
            throw new IllegalArgumentException("Faltan los campos 'nodos' y/o 'aristas'");
        }

        JsonArray nodos = raiz.getAsJsonArray("nodos");
        
        for (int i = 0; i < nodos.size(); i++) {
            JsonObject o = nodos.get(i).getAsJsonObject();
            String id = texto(o, "id", "nodo #" + i);
            String nombre = texto(o, "nombre", "nodo #" + i);
            String tipo = texto(o, "tipo", "nodo #" + i).toLowerCase();

            if (!tipo.equals("bodega") && !tipo.equals("centro") && !tipo.equals("punto_entrega")) {
                throw new IllegalArgumentException("nodo #" + i + ": tipo inválido '" + tipo + "'");
            }
            if (grafo.nodo(id) != null) {
                throw new IllegalArgumentException("nodo #" + i + ": nodo duplicado '" + id + "'");
            }
            grafo.agregarNodo(new Nodo(id, nombre, tipo));
        }

        JsonArray aristas = raiz.getAsJsonArray("aristas");
        for (int i = 0; i < aristas.size(); i++) {
            JsonObject o = aristas.get(i).getAsJsonObject();
            String ctx = "arista #" + i;
            String origen = texto(o, "origen", ctx);
            String destino = texto(o, "destino", ctx);

            if (grafo.nodo(origen) == null || grafo.nodo(destino) == null) {
                throw new IllegalArgumentException(ctx + ": nodo inexistente (" + origen + " -> " + destino + ")");
            }
            double costo = numero(o, "costo_distancia", ctx);
            double capacidad = numero(o, "capacidad_max", ctx);
            if (costo < 0 || capacidad < 0) {
                throw new IllegalArgumentException(ctx + ": costo y capacidad deben ser >= 0");
            }
            boolean activa = !o.has("activa") || o.get("activa").getAsBoolean();

            grafo.agregarArista(new Arista(origen, destino, costo, capacidad, activa));
        }
    }

    private static String texto(JsonObject o, String campo, String ctx) {
        JsonElement e = o.get(campo);
        if (e == null || e.isJsonNull() || e.getAsString().trim().isEmpty()) {
            throw new IllegalArgumentException(ctx + ": falta el campo '" + campo + "'");
        }
        return e.getAsString().trim();
    }

    private static double numero(JsonObject o, String campo, String ctx) {
        JsonElement e = o.get(campo);
        if (e == null || e.isJsonNull()) {
            throw new IllegalArgumentException(ctx + ": falta el campo '" + campo + "'");
        }
        try {
            return e.getAsDouble();
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(ctx + ": '" + campo + "' no es numérico");
        }
    }
}