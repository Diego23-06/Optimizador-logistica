package logistica.algoritmos;

import logistica.estructuras.Lista;
import logistica.estructuras.UnionFind;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

public class Kruskal {

    private Kruskal() {}

    public record ResultadoMST(
            Lista<Arista> aristas,
            double costoTotal,
            boolean esBosque,
            int nodosTroncal,
            int componentes
    ) {}

    public static ResultadoMST calcularRedTroncal(Grafo g) {
        Indice indice = new Indice(g);
        int n = indice.tamano();
        boolean[] esTroncal = new boolean[n];
        int totalNodosTroncal = 0;

        // 1. Filtrar solo bodegas y centros
        for (Nodo nodo : g.nodos()) {
            String tipo = nodo.tipo().trim().toLowerCase();
            if (tipo.equals("bodega") || tipo.equals("centro")) {
                esTroncal[indice.de(nodo.id())] = true;
                totalNodosTroncal++;
            }
        }

        if (totalNodosTroncal == 0) {
            return new ResultadoMST(new Lista<>(), 0.0, false, 0, 0);
        }

        // 2. Matriz de adyacencia no dirigida para quedarse con la arista de menor costo en ambos sentidos
        Arista[][] mejorArista = new Arista[n][n];
        for (Arista a : g.aristas()) {
            if (!a.activa()) continue;

            int u = indice.de(a.origen());
            int v = indice.de(a.destino());

            if (u == v || !esTroncal[u] || !esTroncal[v]) continue;

            int min = Math.min(u, v);
            int max = Math.max(u, v);

            if (mejorArista[min][max] == null || a.costo() < mejorArista[min][max].costo()) {
                mejorArista[min][max] = a;
            }
        }

        // 3. Recolectar aristas únicas y ordenarlas de menor a mayor costo
        Lista<Arista> candidatas = new Lista<>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (mejorArista[i][j] != null) {
                    candidatas.agregar(mejorArista[i][j]);
                }
            }
        }

        Arista[] ordenadas = new Arista[candidatas.tamano()];
        for (int i = 0; i < candidatas.tamano(); i++) {
            ordenadas[i] = candidatas.obtener(i);
        }
        ordenarPorCosto(ordenadas);

        // 4. Aplicar Kruskal con Union-Find
        UnionFind uf = new UnionFind(n);
        Lista<Arista> mst = new Lista<>();
        double costoTotal = 0.0;

        for (Arista a : ordenadas) {
            int u = indice.de(a.origen());
            int v = indice.de(a.destino());
            if (uf.union(u, v)) {
                mst.agregar(a);
                costoTotal += a.costo();
            }
        }

        // Si aristas seleccionadas < nodosTroncal - 1, no todos están conectados (es un bosque)
        boolean esBosque = mst.tamano() < (totalNodosTroncal - 1);
        int componentes = totalNodosTroncal - mst.tamano();

        return new ResultadoMST(mst, costoTotal, esBosque, totalNodosTroncal, componentes);
    }

    // Ordenamiento por inserción propio (sin librerías externas)
    private static void ordenarPorCosto(Arista[] arr) {
        for (int i = 1; i < arr.length; i++) {
            Arista clave = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].costo() > clave.costo()) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = clave;
        }
    }
    
}
