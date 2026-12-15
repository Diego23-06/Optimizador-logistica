package logistica.algoritmos;

import logistica.estructuras.Lista;
import logistica.modelo.Arista;


public record FilaRegreso(String nodo, String vieneDe, double pesoTramo,
        double pesoTotal, String camino) {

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
