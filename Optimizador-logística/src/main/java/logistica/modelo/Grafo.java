package logistica.modelo;

import java.util.Collection;
import java.util.List;

public interface Grafo {
    void agregarNodo(Nodo n);
    void agregarArista(Arista a);
    Nodo nodo(String id);              // null si no existe
    Collection<Nodo> nodos();
    List<Arista> vecinos(String id);   // salidas activas
    List<Arista> aristas();            // todas las activas
}
