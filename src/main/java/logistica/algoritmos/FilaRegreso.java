package logistica.algoritmos;

import logistica.estructuras.Lista;
import logistica.modelo.Arista;


public record FilaRegreso(String nodo, String vieneDe, double pesoTramo,
        double pesoTotal, String camino) {

    /** Matriz de 0 y 1: 1 en [i][j] si la arista i -> j se uso para llegar a j. */
    static String matrizBinaria(String titulo, Indice indice, Arista[] llegada) {
        int n = indice.tamano();
        int[][] m = new int[n][n];
        for (int v = 0; v < n; v++) {
            if (llegada[v] != null) m[indice.de(llegada[v].origen())][v] = 1;
        }
        StringBuilder sb = new StringBuilder("\n--- MATRIZ DE 0 Y 1 DEL RECORRIDO (" + titulo + ") ---\n");
        sb.append(String.format("%-6s", ""));
        for (int j = 0; j < n; j++) sb.append(String.format("%-7s", indice.id(j)));
        sb.append("\n");
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%-6s", indice.id(i)));
            for (int j = 0; j < n; j++) sb.append(String.format("%-7d", m[i][j]));
            sb.append("\n");
        }
        return sb.toString();
    }

    static Lista<FilaRegreso> construir(Indice indice, Lista<Integer> orden, Arista[] llegada) {
        Lista<FilaRegreso> filas = new Lista<>();
        for (int v : orden) {
            StringBuilder camino = new StringBuilder(indice.id(v));
            double total = 0;
            for (Arista a = llegada[v]; a != null; a = llegada[indice.de(a.origen())]) {
                total += a.costo();
                camino.append(" <-(").append(a.costo()).append(")- ").append(a.origen());
            }
            Arista ultima = llegada[v];
            filas.agregar(new FilaRegreso(indice.id(v),
                    ultima == null ? "-" : ultima.origen(),
                    ultima == null ? 0 : ultima.costo(),
                    total, camino.toString()));
        }
        return filas;
    }
}
