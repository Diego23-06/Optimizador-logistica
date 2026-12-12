package logistica.algoritmos;

import java.util.*;
import logistica.modelo.*;

/** Grafo minimo para probar mientras no existe GrafoLista. */
class GrafoPrueba implements Grafo {
    private final Map<String, Nodo> nodos = new LinkedHashMap<>();
    private final List<Arista> aristas = new ArrayList<>();

    public void agregarNodo(Nodo n) { nodos.put(n.id(), n); }
    public void agregarArista(Arista a) { aristas.add(a); }
    public Nodo nodo(String id) { return nodos.get(id); }
    public Collection<Nodo> nodos() { return nodos.values(); }
    public List<Arista> aristas() {
        return aristas.stream().filter(Arista::activa).toList();
    }
    public List<Arista> vecinos(String id) {
        return aristas().stream().filter(a -> a.origen().equals(id)).toList();
    }

    /** B -> C -> P -> B, B -> P cerrada, X -> Y aparte y Z aislado. */
    static GrafoPrueba ejemplo() {
        GrafoPrueba g = new GrafoPrueba();
        g.agregarNodo(new Nodo("B", "Bodega", "bodega"));
        g.agregarNodo(new Nodo("C", "Centro", "centro"));
        for (String id : List.of("P", "X", "Y", "Z")) {
            g.agregarNodo(new Nodo(id, id, "punto_entrega"));
        }
        g.arista("B", "C", true);
        g.arista("C", "P", true);
        g.arista("P", "B", true);
        g.arista("B", "P", false);
        g.arista("X", "Y", true);
        return g;
    }

    void arista(String o, String d, boolean activa) {
        agregarArista(new Arista(o, d, 1, 1, activa));
    }
}
