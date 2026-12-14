package logistica.algoritmos;

import logistica.estructuras.Lista;
import logistica.estructuras.MinHeap;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;

public final class Prim {

    private Prim() {}

    @SuppressWarnings("unchecked")
    public static Kruskal.ResultadoMST calcularMST(Grafo g) {
        Indice indice = new Indice(g);
        int n = indice.tamano();

        if (n == 0) {
            return new Kruskal.ResultadoMST("Prim", new Lista<>(), 0.0, false, 0, 0);
        }

        Lista<Arista>[] adjNoDirigida = new Lista[n];
        for (int i = 0; i < n; i++) {
            adjNoDirigida[i] = new Lista<>();
        }

        for (Arista a : g.aristas()) {
            int u = indice.de(a.origen());
            int v = indice.de(a.destino());
            if (u != -1 && v != -1 && u != v) {
                adjNoDirigida[u].agregar(a);
                adjNoDirigida[v].agregar(new Arista(a.destino(), a.origen(), a.costo(), a.capacidad(), a.activa()));
            }
        }

        boolean[] visitado = new boolean[n];
        Lista<Arista> seleccionadas = new Lista<>();
        double costoTotal = 0.0;
        int componentes = 0;

        for (int inicio = 0; inicio < n; inicio++) {
            if (visitado[inicio]) {
                continue;
            }

            componentes++;
            visitado[inicio] = true;
            MinHeap heap = new MinHeap();

            for (Arista a : adjNoDirigida[inicio]) {
                int vecino = indice.de(a.destino());
                if (!visitado[vecino]) {
                    heap.insertar(a);
                }
            }

            while (!heap.estaVacio()) {
                Arista minArista = heap.extraerMinimo();
                int destino = indice.de(minArista.destino());

                if (visitado[destino]) {
                    continue;
                }

                visitado[destino] = true;
                seleccionadas.agregar(minArista);
                costoTotal += minArista.costo();

                for (Arista siguiente : adjNoDirigida[destino]) {
                    int vecino = indice.de(siguiente.destino());
                    if (!visitado[vecino]) {
                        heap.insertar(siguiente);
                    }
                }
            }
        }

        boolean esBosque = componentes > 1;
        return new Kruskal.ResultadoMST("Prim", seleccionadas, costoTotal, esBosque, n, componentes);
    }
}