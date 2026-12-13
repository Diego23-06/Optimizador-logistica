package logistica.modelo;

import logistica.estructuras.Lista;

public interface Grafo {
    void agregarNodo(Nodo n);
    void agregarArista(Arista a);
    Nodo nodo(String id);
    Lista<Nodo> nodos();
    Lista<Arista> vecinos(String id);
    Lista<Arista> aristas();
}
