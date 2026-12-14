package logistica.algoritmos;

import logistica.estructuras.Lista;
import logistica.estructuras.UnionFind;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;

public final class Kruskal {

    private Kruskal() {}

    public record ResultadoMST(
            String algoritmo,
            Lista<Arista> aristas,
            double costoTotal,
            boolean esBosque,
            int nodosEvaluados,
            int componentes
    ) {
        // Alias de compatibilidad por si VentanaPrincipal consulta nodosTroncal()
        public int nodosTroncal() {
            return nodosEvaluados;
        }
    }

    /** Alias de compatibilidad para la llamada desde VentanaPrincipal. */
    public static ResultadoMST calcularRedTroncal(Grafo g) {
        return calcularMST(g);
    }

    public static ResultadoMST calcularMST(Grafo g) {
        Indice indice = new Indice(g);
        int n = indice.tamano();

        if (n == 0) {
            return new ResultadoMST("Kruskal", new Lista<>(), 0.0, false, 0, 0);
        }

        Lista<Arista> activas = g.aristas();
        Arista[] candidatas = new Arista[activas.tamano()];
        int m = 0;

        for (Arista a : activas) {
            int u = indice.de(a.origen());
            int v = indice.de(a.destino());
            if (u != -1 && v != -1 && u != v) {
                candidatas[m++] = a;
            }
        }

        if (m > 1) {
            mergeSort(candidatas, 0, m - 1);
        }

        UnionFind uf = new UnionFind(n);
        Lista<Arista> seleccionadas = new Lista<>();
        double costoTotal = 0.0;

        for (int i = 0; i < m; i++) {
            Arista a = candidatas[i];
            int u = indice.de(a.origen());
            int v = indice.de(a.destino());
            if (uf.unir(u, v)) {
                seleccionadas.agregar(a);
                costoTotal += a.costo();
                if (seleccionadas.tamano() == n - 1) {
                    break;
                }
            }
        }

        int componentes = uf.componentes();
        boolean esBosque = componentes > 1;

        return new ResultadoMST("Kruskal", seleccionadas, costoTotal, esBosque, n, componentes);
    }

    private static void mergeSort(Arista[] arr, int izq, int der) {
        if (izq >= der) return;
        int mid = izq + (der - izq) / 2;
        mergeSort(arr, izq, mid);
        mergeSort(arr, mid + 1, der);
        mezclar(arr, izq, mid, der);
    }

    private static void mezclar(Arista[] arr, int izq, int mid, int der) {
        int n1 = mid - izq + 1;
        int n2 = der - mid;
        Arista[] L = new Arista[n1];
        Arista[] R = new Arista[n2];
        System.arraycopy(arr, izq, L, 0, n1);
        System.arraycopy(arr, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = izq;
        while (i < n1 && j < n2) {
            if (L[i].costo() <= R[j].costo()) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
}