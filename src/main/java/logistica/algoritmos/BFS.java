package logistica.algoritmos;

import java.util.Optional;
import logistica.estructuras.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;

public final class BFS {
    private BFS() {}

    public static Optional<Lista<String>> rutaMenosParadas(Grafo g, String origen, String destino) {
        Indice indice = new Indice(g);
        int o = indice.de(origen);
        int d = indice.de(destino);
        int[] previo = new int[indice.tamano()];
        recorrer(g, indice, o, previo);
        if (previo[d] == SIN_VISITAR) return Optional.empty();
        return Optional.of(reconstruir(indice, previo, d));
    }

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

    public static Lista<FilaRegreso> tablaRegreso(Grafo g, String origen) {
        Indice indice = new Indice(g);
        Lista<Integer> orden = new Lista<>();
        Arista[] llegada = arbol(g, indice, indice.de(origen), orden);
        return FilaRegreso.construir(indice, orden, llegada);
    }

    /** Matriz de 0 y 1 con las aristas que uso BFS para llegar a cada nodo. */
    public static String matrizRecorrido(Grafo g, String origen) {
        Indice indice = new Indice(g);
        Arista[] llegada = arbol(g, indice, indice.de(origen), new Lista<>());
        return FilaRegreso.matrizBinaria("BFS", indice, llegada);
    }

    /** llegada[v] = arista por la que BFS alcanzo v (null en el origen y en no alcanzados). */
    private static Arista[] arbol(Grafo g, Indice indice, int o, Lista<Integer> orden) {
        boolean[] visitado = new boolean[indice.tamano()];
        Arista[] llegada = new Arista[indice.tamano()];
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
        return llegada;
    }

    private static final int SIN_VISITAR = -2;
    private static final int ES_ORIGEN = -1;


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
