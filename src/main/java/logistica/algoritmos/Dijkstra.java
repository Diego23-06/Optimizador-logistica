package logistica.algoritmos;

import java.util.Optional;
import logistica.estructuras.Lista;
import logistica.estructuras.MinHeap;
import logistica.estructuras.Pila;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;

/**
 * Camino de menor costo desde un origen (aristas dirigidas, costos >= 0).
 * Usa el MinHeap propio: O((V + E) log V).
 */
public final class Dijkstra {
    private Dijkstra() {}

    /** Ruta de menor costo entre origen y destino, o vacio si no hay ruta. */
    public static Optional<ResultadoRuta> rutaMasCorta(Grafo g, String origen, String destino) {
        validarCostos(g);
        Indice indice = new Indice(g);
        int o = indice.de(origen);
        int d = indice.de(destino);
        double[] dist = new double[indice.tamano()];
        Arista[] llegada = arbol(g, indice, o, d, dist, new Lista<>());
        if (dist[d] == Double.POSITIVE_INFINITY) return Optional.empty();

        // Se sigue llegada[] hacia atras y una pila invierte el orden.
        Pila<String> pila = new Pila<>();
        for (Arista a = llegada[d]; a != null; a = llegada[indice.de(a.origen())]) {
            pila.apilar(a.destino());
        }
        Lista<String> camino = new Lista<>();
        camino.agregar(origen);
        while (!pila.estaVacia()) camino.agregar(pila.desapilar());
        return Optional.of(new ResultadoRuta(camino, dist[d]));
    }

    /** Camino de regreso y pesos de cada nodo alcanzable desde el origen. */
    public static Lista<FilaRegreso> tablaRegreso(Grafo g, String origen) {
        validarCostos(g);
        Indice indice = new Indice(g);
        Lista<Integer> orden = new Lista<>();
        Arista[] llegada = arbol(g, indice, indice.de(origen), -1,
                new double[indice.tamano()], orden);
        return FilaRegreso.construir(indice, orden, llegada);
    }

    /** Matriz de 0 y 1 con las aristas del arbol de caminos minimos. */
    public static String matrizRecorrido(Grafo g, String origen) {
        validarCostos(g);
        Indice indice = new Indice(g);
        Arista[] llegada = arbol(g, indice, indice.de(origen), -1,
                new double[indice.tamano()], new Lista<>());
        return FilaRegreso.matrizBinaria("Dijkstra", indice, llegada);
    }

    /**
     * Llena dist[] y devuelve llegada[v] = arista por la que se alcanzo v con menor costo.
     * orden recibe los nodos en el orden en que quedan definitivos. Si parar >= 0,
     * termina en cuanto ese nodo queda definitivo.
     */
    private static Arista[] arbol(Grafo g, Indice indice, int o, int parar,
            double[] dist, Lista<Integer> orden) {
        int n = indice.tamano();
        for (int i = 0; i < n; i++) dist[i] = Double.POSITIVE_INFINITY;
        Arista[] llegada = new Arista[n];
        boolean[] definitivo = new boolean[n];

        // El MinHeap ordena Aristas por costo: se guardan pares (nodo, distancia acumulada)
        // como Arista(origen, nodo, distancia). Las entradas viejas se descartan al sacarlas.
        MinHeap heap = new MinHeap();
        dist[o] = 0;
        heap.insertar(new Arista(indice.id(o), indice.id(o), 0, 0, true));

        while (!heap.estaVacio()) {
            Arista tope = heap.extraerMinimo();
            int u = indice.de(tope.destino());
            if (definitivo[u]) continue;
            definitivo[u] = true;
            orden.agregar(u);
            if (u == parar) break;
            for (Arista a : g.vecinos(indice.id(u))) {
                int v = indice.de(a.destino());
                if (definitivo[v]) continue;
                double nueva = dist[u] + a.costo();
                if (nueva < dist[v]) {
                    dist[v] = nueva;
                    llegada[v] = a;
                    heap.insertar(new Arista(a.origen(), a.destino(), nueva, 0, true));
                }
            }
        }
        return llegada;
    }

    private static void validarCostos(Grafo g) {
        for (Arista a : g.aristas()) {
            if (a.costo() < 0) {
                throw new IllegalArgumentException("Dijkstra no admite costos negativos: "
                        + a.origen() + " -> " + a.destino() + " (" + a.costo() + ")");
            }
        }
    }
}
