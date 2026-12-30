package logistica.modelo;

import logistica.estructuras.Lista;


public class MatrizAdyacencia implements Grafo {

    private final Lista<Nodo> nodos = new Lista<>();
    private Arista[][] matriz = new Arista[8][8];
    private int[] orden = new int[16];

    private int limiteInferior(String id) {
        int izq = 0, der = nodos.tamano();
        while (izq < der) {
            int medio = (izq + der) / 2;
            if (nodos.obtener(orden[medio]).id().compareTo(id) < 0)
                izq = medio + 1;
            else
                der = medio;
        }
        return izq;
    }

    private int indice(String id) {
        int p = limiteInferior(id);
        if (p < nodos.tamano() && nodos.obtener(orden[p]).id().equals(id))
            return orden[p];
        return -1;
    }

    @Override
    public void agregarNodo(Nodo n) {
        int p = limiteInferior(n.id());
        if (p < nodos.tamano() && nodos.obtener(orden[p]).id().equals(n.id())) {
            throw new IllegalArgumentException("Nodo duplicado: " + n.id());
        }
        if (nodos.tamano() == matriz.length) {
            crecer();
        }
        if (nodos.tamano() == orden.length) {
            int[] nuevo = new int[orden.length * 2];
            System.arraycopy(orden, 0, nuevo, 0, nodos.tamano());
            orden = nuevo;
        }
        for (int k = nodos.tamano(); k > p; k--)
            orden[k] = orden[k - 1];
        orden[p] = nodos.tamano();
        nodos.agregar(n);
    }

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
        matriz[i][j] = a;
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
    public Lista<Arista> vecinos(String id) {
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
    public Lista<Arista> aristas() {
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

    @Override
    public boolean cambiarEstado(String origen, String destino, boolean activa) {
        int i = indice(origen);
        int j = indice(destino);
        if (i == -1 || j == -1) {
            throw new IllegalArgumentException("Nodo inexistente: " + origen + " -> " + destino);
        }
        Arista a = matriz[i][j];
        if (a == null) return false;
        matriz[i][j] = new Arista(a.origen(), a.destino(), a.costo(), a.capacidad(), activa);
        return true;
    }

    public Arista arista(int i, int j) {
        return matriz[i][j];
    }

    /** Matriz de 0 y 1: 1 si existe una arista activa de i a j, 0 si no. */
    public String matrizBinaria() {
        StringBuilder sb = new StringBuilder("--- MATRIZ DE ADYACENCIA (0 y 1) ---\n");
        sb.append(String.format("%-6s", ""));
        for (int j = 0; j < nodos.tamano(); j++) {
            sb.append(String.format("%-7s", nodos.obtener(j).id()));
        }
        sb.append("\n");
        for (int i = 0; i < nodos.tamano(); i++) {
            sb.append(String.format("%-6s", nodos.obtener(i).id()));
            for (int j = 0; j < nodos.tamano(); j++) {
                Arista a = matriz[i][j];
                sb.append(String.format("%-7s", (a != null && a.activa()) ? "1" : "0"));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return matrizDeCostos() + "\n" + matrizBinaria();
    }

    /** Matriz con el costo de cada arista activa; "-" si no hay arista. */
    public String matrizDeCostos() {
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
                sb.append(String.format("%-7s",
                        (a == null || !a.activa()) ? "-" : String.valueOf(a.costo())));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}