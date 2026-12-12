package logistica.algoritmos;

import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

/**
 * Numera los nodos de 0 a V-1: ids en un arreglo ordenado (merge sort)
 * y busqueda binaria, O(log V). Asi se usan arreglos para marcar nodos.
 */
final class Indice {
    private final String[] ids;

    Indice(Grafo g) {
        ids = new String[g.nodos().tamano()];
        int i = 0;
        for (Nodo n : g.nodos()) ids[i++] = n.id();
        ordenar(new String[ids.length], 0, ids.length);
    }

    int tamano() { return ids.length; }

    String id(int i) { return ids[i]; }

    /** Posicion del id; lanza excepcion si el nodo no existe. */
    int de(String id) {
        int izq = 0, der = ids.length - 1;
        while (izq <= der) {
            int medio = (izq + der) / 2;
            int c = ids[medio].compareTo(id);
            if (c == 0) return medio;
            if (c < 0) izq = medio + 1;
            else der = medio - 1;
        }
        throw new IllegalArgumentException("No existe el nodo: " + id);
    }

    /** Merge sort del tramo [desde, hasta). */
    private void ordenar(String[] aux, int desde, int hasta) {
        if (hasta - desde < 2) return;
        int medio = (desde + hasta) / 2;
        ordenar(aux, desde, medio);
        ordenar(aux, medio, hasta);
        for (int k = desde; k < hasta; k++) aux[k] = ids[k];
        int i = desde, j = medio;
        for (int k = desde; k < hasta; k++) {
            if (j >= hasta || (i < medio && aux[i].compareTo(aux[j]) <= 0)) ids[k] = aux[i++];
            else ids[k] = aux[j++];
        }
    }
}
