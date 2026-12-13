package logistica.algoritmos;

import java.util.Optional;
import logistica.estructuras.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;

/** Busqueda en anchura: rutas con menos paradas (ignora costos). O((V + E) log V). */
public final class BFS {
    private BFS() {}

    /** Secuencia de ids desde origen hasta destino, o vacio si no hay ruta. */
    public static Optional<Lista<String>> rutaMenosParadas(Grafo g, String origen, String destino) {
        Indice indice = new Indice(g);
        int o = indice.de(origen);
        int d = indice.de(destino);
        int[] previo = new int[indice.tamano()];
        recorrer(g, indice, o, previo);
        if (previo[d] == SIN_VISITAR) return Optional.empty();
        return Optional.of(reconstruir(indice, previo, d));
    }

    /** Ruta con menos paradas a cada punto de entrega alcanzable. */
    public static Lista<Lista<String>> rutasAPuntosDeEntrega(Grafo g, String origen) {
        Indice indice = new Indice(g);
        int[] previo = new int[indice.tamano()];
        Lista<String> orden = recorrer(g, indice, indice.de(origen), previo);
        Lista<Lista<String>> rutas = new Lista<>();
        for (String id : orden) {
            if ("punto_entrega".equals(g.nodo(id).tipo())) {
                rutas.agregar(reconstruir(indice, previo, indice.de(id)));
            }
        }
        return rutas;
    }

    /** Camino de regreso y pesos de cada nodo alcanzado por BFS. */
    public static Lista<FilaRegreso> tablaRegreso(Grafo g, String origen) {
        Indice indice = new Indice(g);
        int o = indice.de(origen);
        boolean[] visitado = new boolean[indice.tamano()];
        Arista[] llegada = new Arista[indice.tamano()];
        Lista<Integer> orden = new Lista<>();
        Cola<Integer> cola = new Cola<>();
        visitado[o] = true;
        cola.encolar(o);
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            orden.agregar(actual);
            for (Arista a : g.vecinos(indice.id(actual))) {
                int v = indice.de(a.destino());
                if (!visitado[v]) {
                    visitado[v] = true;
                    llegada[v] = a;
                    cola.encolar(v);
                }
            }
        }
        return FilaRegreso.construir(indice, orden, llegada);
    }

    private static final int SIN_VISITAR = -2;
    private static final int ES_ORIGEN = -1;

    /** Llena previo[] y devuelve los ids en el orden en que se alcanzaron. */
    private static Lista<String> recorrer(Grafo g, Indice indice, int origen, int[] previo) {
        for (int i = 0; i < previo.length; i++) previo[i] = SIN_VISITAR;
        Lista<String> orden = new Lista<>();
        Cola<Integer> cola = new Cola<>();
        previo[origen] = ES_ORIGEN;
        cola.encolar(origen);
        while (!cola.estaVacia()) {
            int actual = cola.desencolar();
            orden.agregar(indice.id(actual));
            for (Arista a : g.vecinos(indice.id(actual))) {
                int v = indice.de(a.destino());
                if (previo[v] == SIN_VISITAR) {
                    previo[v] = actual;
                    cola.encolar(v);
                }
            }
        }
        return orden;
    }

    /** Se recorre hacia atras con una pila para obtener el orden correcto. */
    private static Lista<String> reconstruir(Indice indice, int[] previo, int destino) {
        Pila<String> pila = new Pila<>();
        for (int i = destino; i != ES_ORIGEN; i = previo[i]) {
            pila.apilar(indice.id(i));
        }
        Lista<String> ruta = new Lista<>();
        while (!pila.estaVacia()) ruta.agregar(pila.desapilar());
        return ruta;
    }
}
