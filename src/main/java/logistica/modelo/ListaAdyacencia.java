package logistica.modelo;

import logistica.estructuras.Lista;

/**
 * Grafo dirigido y ponderado con lista de adyacencia. Espacio: O(|V| + |E|).
 */
public class ListaAdyacencia implements Grafo {

    private final Lista<Nodo> nodos = new Lista<>();
    // adyacencia.obtener(i) = aristas que salen del nodo en la posición i
    private final Lista<Lista<Arista>> adyacencia = new Lista<>();

    /** Posición del nodo con ese id, o -1 si no existe. O(|V|). */
    private int indice(String id) {
        for (int i = 0; i < nodos.tamano(); i++) {
            if (nodos.obtener(i).id().equals(id))
                return i;
        }
        return -1;
    }

    @Override
    public void agregarNodo(Nodo n) {
        if (indice(n.id()) != -1) {
            throw new IllegalArgumentException("Nodo duplicado: " + n.id());
        }
        nodos.agregar(n);
        adyacencia.agregar(new Lista<>());
    }

    @Override
    public void agregarArista(Arista a) {
        int i = indice(a.origen());
        if (i == -1 || indice(a.destino()) == -1) {
            throw new IllegalArgumentException(
                    "Nodo inexistente: " + a.origen() + " -> " + a.destino());
        }
        adyacencia.obtener(i).agregar(a); // dirigida: solo en el origen
    }

    @Override
    public Nodo nodo(String id) {
        int i = indice(id);
        return i == -1 ? null : nodos.obtener(i);
    }

    @Override
    public Lista<Nodo> nodos() {
        return nodos;
    }

    @Override
    public Lista<Arista> vecinos(String id) { // O(grado del nodo)
        int i = indice(id);
        if (i == -1)
            throw new IllegalArgumentException("Nodo inexistente: " + id);
        Lista<Arista> activas = new Lista<>();
        for (Arista a : adyacencia.obtener(i)) {
            if (a.activa())
                activas.agregar(a);
        }
        return activas;
    }

    @Override
    public Lista<Arista> aristas() { // O(|V| + |E|)
        Lista<Arista> todas = new Lista<>();
        for (Lista<Arista> salientes : adyacencia) {
            for (Arista a : salientes) {
                if (a.activa())
                    todas.agregar(a);
            }
        }
        return todas;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("--- LISTA DE ADYACENCIA ---\n");
        for (int i = 0; i < nodos.tamano(); i++) {
            sb.append(nodos.obtener(i).id()).append(" -> ");
            for (Arista a : adyacencia.obtener(i)) {
                if (!a.activa())
                    continue;
                sb.append(a.destino()).append("(").append(a.costo()).append(") -> ");
            }
            sb.append("null\n");
        }
        return sb.toString();
    }
}
