package logistica.algoritmos;

import logistica.estructuras.*;
import logistica.modelo.*;

/** Grafo minimo para probar mientras no existe GrafoLista. */
class GrafoPrueba implements Grafo {
    private final Lista<Nodo> nodos = new Lista<>();
    private final Lista<Arista> todas = new Lista<>();

    public void agregarNodo(Nodo n) { nodos.agregar(n); }
    public void agregarArista(Arista a) { todas.agregar(a); }
    public Nodo nodo(String id) {
        for (Nodo n : nodos) if (n.id().equals(id)) return n;
        return null;
    }

    public Lista<Nodo> nodos() { return nodos; }

    public boolean cambiarEstado(String origen, String destino, boolean activa) {
        if (nodo(origen) == null || nodo(destino) == null) {
            throw new IllegalArgumentException("Nodo inexistente: " + origen + " -> " + destino);
        }
        boolean encontrada = false;
        for (int k = 0; k < todas.tamano(); k++) {
            Arista a = todas.obtener(k);
            if (a.origen().equals(origen) && a.destino().equals(destino)) {
                todas.establecer(k, new Arista(a.origen(), a.destino(), a.costo(), a.capacidad(), activa));
                encontrada = true;
            }
        }
        return encontrada;
    }

    public Lista<Arista> aristas() {
        Lista<Arista> lista = new Lista<>();
        for (Arista a : todas) if (a.activa()) lista.agregar(a);
        return lista;
    }

    public Lista<Arista> vecinos(String id) {
        Lista<Arista> lista = new Lista<>();
        for (Arista a : aristas()) if (a.origen().equals(id)) lista.agregar(a);
        return lista;
    }

    /** B -> C -> P -> B, B -> P cerrada, X -> Y aparte y Z aislado. */
    static GrafoPrueba ejemplo() {
        GrafoPrueba g = new GrafoPrueba();
        g.agregarNodo(new Nodo("B", "Bodega", "bodega"));
        g.agregarNodo(new Nodo("C", "Centro", "centro"));
        for (String id : new String[] {"P", "X", "Y", "Z"}) {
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
