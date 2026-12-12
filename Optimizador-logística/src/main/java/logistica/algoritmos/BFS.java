package logistica.algoritmos;

import java.util.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

/** Busqueda en anchura: rutas con menos paradas (ignora costos). O(V + E) con lista. */
public final class BFS {
    private BFS() {}

    /** Secuencia de ids desde origen hasta destino, o vacio si no hay ruta. */
    public static Optional<List<String>> rutaMenosParadas(Grafo g, String origen, String destino) {
        validar(g, origen);
        validar(g, destino);
        Map<String, String> previo = recorrer(g, origen);
        if (!previo.containsKey(destino)) return Optional.empty();
        return Optional.of(reconstruir(previo, destino));
    }

    /** Ruta con menos paradas a cada punto de entrega alcanzable. */
    public static Map<String, List<String>> rutasAPuntosDeEntrega(Grafo g, String origen) {
        validar(g, origen);
        Map<String, String> previo = recorrer(g, origen);
        Map<String, List<String>> rutas = new LinkedHashMap<>();
        for (String id : previo.keySet()) {
            if ("punto_entrega".equals(g.nodo(id).tipo())) {
                rutas.put(id, reconstruir(previo, id));
            }
        }
        return rutas;
    }

    /** Para cada nodo alcanzado guarda desde que nodo se llego (null en el origen). */
    private static Map<String, String> recorrer(Grafo g, String origen) {
        Map<String, String> previo = new LinkedHashMap<>();
        Queue<String> cola = new ArrayDeque<>();
        previo.put(origen, null);
        cola.add(origen);
        while (!cola.isEmpty()) {
            String actual = cola.remove();
            for (Arista a : g.vecinos(actual)) {
                if (!previo.containsKey(a.destino())) {
                    previo.put(a.destino(), actual);
                    cola.add(a.destino());
                }
            }
        }
        return previo;
    }

    private static List<String> reconstruir(Map<String, String> previo, String destino) {
        LinkedList<String> ruta = new LinkedList<>();
        for (String id = destino; id != null; id = previo.get(id)) {
            ruta.addFirst(id);
        }
        return ruta;
    }

    private static void validar(Grafo g, String id) {
        Nodo n = g.nodo(id);
        if (n == null) throw new IllegalArgumentException("No existe el nodo: " + id);
    }
}
