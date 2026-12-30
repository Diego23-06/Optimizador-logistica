package logistica.modelo;

import logistica.estructuras.Lista;


public class ListaAdyacencia implements Grafo {

    private final Lista<Nodo> nodos = new Lista<>();
    private final Lista<Lista<Arista>> adyacencia = new Lista<>();
    private int[] orden = new int[16];

    private int limiteInferior(String id) {
        int izq = 0, der = nodos.tamano();
        while (izq < der) {
            int medio = (izq + der) / 2;
            if (nodos.obtener(orden[medio]).id().compareTo(id) < 0) izq = medio + 1;
            else der = medio;
        }
        return izq;
    }

    private int indice(String id) {
        int p = limiteInferior(id);
        if (p < nodos.tamano() && nodos.obtener(orden[p]).id().equals(id)) return orden[p];
        return -1;
    }

    @Override
    public void agregarNodo(Nodo n) {
        int p = limiteInferior(n.id());
        if (p < nodos.tamano() && nodos.obtener(orden[p]).id().equals(n.id())) {
            throw new IllegalArgumentException("Nodo duplicado: " + n.id());
        }
        if (nodos.tamano() == orden.length) {
            int[] nuevo = new int[orden.length * 2];
            System.arraycopy(orden, 0, nuevo, 0, nodos.tamano());
            orden = nuevo;
        }
        for (int k = nodos.tamano(); k > p; k--) orden[k] = orden[k - 1];
        orden[p] = nodos.tamano();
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
        adyacencia.obtener(i).agregar(a);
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
        if (i == -1) throw new IllegalArgumentException("Nodo inexistente: " + id);
        Lista<Arista> activas = new Lista<>();
        for (Arista a : adyacencia.obtener(i)) {
            if (a.activa()) activas.agregar(a);
        }
        return activas;
    }

    @Override
    public Lista<Arista> aristas() {
        Lista<Arista> todas = new Lista<>();
        for (Lista<Arista> salientes : adyacencia) {
            for (Arista a : salientes) {
                if (a.activa()) todas.agregar(a);
            }
        }
        return todas;
    }

    @Override
    public boolean cambiarEstado(String origen, String destino, boolean activa) {
        int i = indice(origen);
        if (i == -1 || indice(destino) == -1) {
            throw new IllegalArgumentException("Nodo inexistente: " + origen + " -> " + destino);
        }
        Lista<Arista> salientes = adyacencia.obtener(i);
        boolean encontrada = false;
        for (int k = 0; k < salientes.tamano(); k++) {
            Arista a = salientes.obtener(k);
            if (a.destino().equals(destino)) {
                salientes.establecer(k,
                        new Arista(a.origen(), a.destino(), a.costo(), a.capacidad(), activa));
                encontrada = true;
            }
        }
        return encontrada;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("--- LISTA DE ADYACENCIA ---\n");
        for (int i = 0; i < nodos.tamano(); i++) {
            sb.append(nodos.obtener(i).id()).append(" -> ");
            for (Arista a : adyacencia.obtener(i)) {
                if (!a.activa()) continue;
                sb.append(a.destino()).append("(").append(a.costo()).append(") -> ");
            }
            sb.append("null\n");
        }
        return sb.toString();
    }
}