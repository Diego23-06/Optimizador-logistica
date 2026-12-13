package logistica.modelo;

import logistica.estructuras.Lista;

public interface Grafo {
    void agregarNodo(Nodo n);
    void agregarArista(Arista a);
    Nodo nodo(String id);              // null si no existe
    Lista<Nodo> nodos();
    Lista<Arista> vecinos(String id);  // salidas activas
    Lista<Arista> aristas();           // todas las activas
}
