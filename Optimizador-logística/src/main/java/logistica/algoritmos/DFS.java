package logistica.algoritmos;

import java.util.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

/** Busqueda en profundidad: conectividad, componentes y ciclos. */
public final class DFS {
    private DFS() {}

    private enum Estado { EN_PROCESO, TERMINADO }

    /** Nodos a los que se puede llegar desde el origen, en orden de visita. */
    public static Set<String> alcanzables(Grafo g, String origen) {
        if (g.nodo(origen) == null) {
            throw new IllegalArgumentException("No existe el nodo: " + origen);
        }
        Set<String> visitados = new LinkedHashSet<>();
        visitar(g, origen, visitados);
        return visitados;
    }

    private static void visitar(Grafo g, String actual, Set<String> visitados) {
        visitados.add(actual);
        for (Arista a : g.vecinos(actual)) {
            if (!visitados.contains(a.destino())) {
                visitar(g, a.destino(), visitados);
            }
        }
    }

    public static Set<String> inalcanzables(Grafo g, String origen) {
        Set<String> alcanzados = alcanzables(g, origen);
        Set<String> resto = new LinkedHashSet<>();
        for (Nodo n : g.nodos()) {
            if (!alcanzados.contains(n.id())) resto.add(n.id());
        }
        return resto;
    }

    /** Nodos sin ninguna arista activa, ni de entrada ni de salida. */
    public static Set<String> aislados(Grafo g) {
        Set<String> resto = new LinkedHashSet<>();
        for (Nodo n : g.nodos()) resto.add(n.id());
        for (Arista a : g.aristas()) {
            resto.remove(a.origen());
            resto.remove(a.destino());
        }
        return resto;
    }

    /** Componentes conexas ignorando la direccion de las aristas. */
    public static List<Set<String>> componentes(Grafo g) {
        Map<String, List<String>> noDirigido = new HashMap<>();
        for (Nodo n : g.nodos()) noDirigido.put(n.id(), new ArrayList<>());
        for (Arista a : g.aristas()) {
            noDirigido.get(a.origen()).add(a.destino());
            noDirigido.get(a.destino()).add(a.origen());
        }
        List<Set<String>> componentes = new ArrayList<>();
        Set<String> visitados = new HashSet<>();
        for (Nodo n : g.nodos()) {
            if (!visitados.contains(n.id())) {
                Set<String> componente = new LinkedHashSet<>();
                agrupar(noDirigido, n.id(), visitados, componente);
                componentes.add(componente);
            }
        }
        return componentes;
    }

    private static void agrupar(Map<String, List<String>> ady, String actual,
            Set<String> visitados, Set<String> componente) {
        visitados.add(actual);
        componente.add(actual);
        for (String vecino : ady.get(actual)) {
            if (!visitados.contains(vecino)) {
                agrupar(ady, vecino, visitados, componente);
            }
        }
    }

    /** Un ciclo dirigido (empieza y termina en el mismo nodo), o vacio. */
    public static Optional<List<String>> buscarCiclo(Grafo g) {
        Map<String, Estado> estados = new HashMap<>();
        List<String> camino = new ArrayList<>();
        for (Nodo n : g.nodos()) {
            if (!estados.containsKey(n.id())) {
                List<String> ciclo = explorar(g, n.id(), estados, camino);
                if (ciclo != null) return Optional.of(ciclo);
            }
        }
        return Optional.empty();
    }

    private static List<String> explorar(Grafo g, String actual,
            Map<String, Estado> estados, List<String> camino) {
        estados.put(actual, Estado.EN_PROCESO);
        camino.add(actual);
        for (Arista a : g.vecinos(actual)) {
            Estado estado = estados.get(a.destino());
            if (estado == Estado.EN_PROCESO) {   // volvimos a un nodo del camino actual
                List<String> ciclo = new ArrayList<>(
                        camino.subList(camino.indexOf(a.destino()), camino.size()));
                ciclo.add(a.destino());
                return ciclo;
            }
            if (estado == null) {
                List<String> ciclo = explorar(g, a.destino(), estados, camino);
                if (ciclo != null) return ciclo;
            }
        }
        camino.remove(camino.size() - 1);
        estados.put(actual, Estado.TERMINADO);
        return null;
    }
}
