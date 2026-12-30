package logistica.modelo;

import logistica.estructuras.Lista;

public interface Grafo {
    void agregarNodo(Nodo n);
    void agregarArista(Arista a);
    Nodo nodo(String id);
    Lista<Nodo> nodos();
    Lista<Arista> vecinos(String id);
    Lista<Arista> aristas();

    /**
     * Cierra (activa = false) o reabre (activa = true) las aristas origen -> destino.
     * Devuelve false si no existe ninguna arista entre ambos nodos; lanza
     * IllegalArgumentException si alguno de los nodos no existe.
     */
    boolean cambiarEstado(String origen, String destino, boolean activa);
}
