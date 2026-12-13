package logistica.modelo;

import logistica.estructuras.Lista;

/** Grafo dirigido y ponderado con matriz de adyacencia. Espacio: O(|V|^2). */
public class MatrizAdyacencia implements Grafo {

    private final Lista<Nodo> nodos = new Lista<>();
    private Arista[][] matriz = new Arista[8][8]; // matriz[i][j] = arista i -> j, o null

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
        if (nodos.tamano() == matriz.length) {
            crecer();
        }
        nodos.agregar(n);
    }

    /** Duplica el tamaño de la matriz y copia lo existente. */
    private void crecer() {
        Arista[][] nueva = new Arista[matriz.length * 2][matriz.length * 2];
        for (int i = 0; i < nodos.tamano(); i++) {
            for (int j = 0; j < nodos.tamano(); j++) {
                nueva[i][j] = matriz[i][j];
            }
        }
        matriz = nueva;
    }

    @Override
    public void agregarArista(Arista a) {
        int i = indice(a.origen());
        int j = indice(a.destino());
        if (i == -1 || j == -1) {
            throw new IllegalArgumentException(
                    "Nodo inexistente: " + a.origen() + " -> " + a.destino());
        }
        matriz[i][j] = a; // si ya había una arista i -> j, se reemplaza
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
    public Lista<Arista> vecinos(String id) { // O(|V|): recorre la fila completa
        int i = indice(id);
        if (i == -1)
            throw new IllegalArgumentException("Nodo inexistente: " + id);
        Lista<Arista> activas = new Lista<>();
        for (int j = 0; j < nodos.tamano(); j++) {
            Arista a = matriz[i][j];
            if (a != null && a.activa())
                activas.agregar(a);
        }
        return activas;
    }

    @Override
    public Lista<Arista> aristas() { // O(|V|^2): recorre toda la matriz
        Lista<Arista> todas = new Lista<>();
        for (int i = 0; i < nodos.tamano(); i++) {
            for (int j = 0; j < nodos.tamano(); j++) {
                Arista a = matriz[i][j];
                if (a != null && a.activa())
                    todas.agregar(a);
            }
        }
        return todas;
    }

    /**
     * Consulta de una arista por posiciones: O(1). Es lo que se mide en el
     * benchmark.
     */
    public Arista arista(int i, int j) {
        return matriz[i][j];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("--- MATRIZ DE ADYACENCIA (costos) ---\n");
        sb.append(String.format("%-6s", ""));
        for (int j = 0; j < nodos.tamano(); j++) {
            sb.append(String.format("%-7s", nodos.obtener(j).id()));
        }
        sb.append("\n");
        for (int i = 0; i < nodos.tamano(); i++) {
            sb.append(String.format("%-6s", nodos.obtener(i).id()));
            for (int j = 0; j < nodos.tamano(); j++) {
                Arista a = matriz[i][j];
                sb.append(String.format("%-7s", a == null ? "-" : String.valueOf(a.costo())));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}