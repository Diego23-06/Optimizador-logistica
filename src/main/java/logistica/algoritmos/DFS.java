package logistica.algoritmos;

import java.util.Optional;
import logistica.estructuras.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.Nodo;

/** Busqueda en profundidad: conectividad, componentes y ciclos. */
public final class DFS {
    private DFS() {}

    private static final int SIN_VISITAR = 0, EN_PROCESO = 1, TERMINADO = 2;

    /** Nodos a los que se puede llegar desde el origen, en orden de visita. */
    public static Lista<String> alcanzables(Grafo g, String origen) {
        Indice indice = new Indice(g);
        boolean[] visitado = new boolean[indice.tamano()];
        Lista<String> orden = new Lista<>();
        Pila<Integer> pila = new Pila<>();
        pila.apilar(indice.de(origen));
        while (!pila.estaVacia()) {
            int actual = pila.desapilar();
            if (visitado[actual]) continue;
            visitado[actual] = true;
            orden.agregar(indice.id(actual));
            for (Arista a : g.vecinos(indice.id(actual))) {
                int v = indice.de(a.destino());
                if (!visitado[v]) pila.apilar(v);
            }
        }
        return orden;
    }

    /** Camino de regreso y pesos de cada nodo alcanzado por DFS. */
    public static Lista<FilaRegreso> tablaRegreso(Grafo g, String origen) {
        Indice indice = new Indice(g);
        int o = indice.de(origen);
        boolean[] visitado = new boolean[indice.tamano()];
        Arista[] llegada = new Arista[indice.tamano()];
        Lista<Integer> orden = new Lista<>();
        Pila<Arista> pila = new Pila<>();   // aristas pendientes de recorrer
        visitado[o] = true;
        orden.agregar(o);
        for (Arista a : g.vecinos(origen)) pila.apilar(a);
        while (!pila.estaVacia()) {
            Arista a = pila.desapilar();
            int v = indice.de(a.destino());
            if (visitado[v]) continue;
            visitado[v] = true;
            llegada[v] = a;
            orden.agregar(v);
            for (Arista siguiente : g.vecinos(a.destino())) pila.apilar(siguiente);
        }
        return FilaRegreso.construir(indice, orden, llegada);
    }

    public static Lista<String> inalcanzables(Grafo g, String origen) {
        Indice indice = new Indice(g);
        boolean[] alcanzado = new boolean[indice.tamano()];
        for (String id : alcanzables(g, origen)) alcanzado[indice.de(id)] = true;
        return sinMarca(g, indice, alcanzado);
    }

    /** Nodos sin ninguna arista activa, ni de entrada ni de salida. */
    public static Lista<String> aislados(Grafo g) {
        Indice indice = new Indice(g);
        boolean[] conArista = new boolean[indice.tamano()];
        for (Arista a : g.aristas()) {
            conArista[indice.de(a.origen())] = true;
            conArista[indice.de(a.destino())] = true;
        }
        return sinMarca(g, indice, conArista);
    }

    private static Lista<String> sinMarca(Grafo g, Indice indice, boolean[] marca) {
        Lista<String> resto = new Lista<>();
        for (Nodo n : g.nodos()) {
            if (!marca[indice.de(n.id())]) resto.agregar(n.id());
        }
        return resto;
    }

    /** Componentes conexas ignorando la direccion de las aristas. */
    public static Lista<Lista<String>> componentes(Grafo g) {
        Indice indice = new Indice(g);
        Lista<Lista<Integer>> noDirigido = new Lista<>();
        for (int i = 0; i < indice.tamano(); i++) noDirigido.agregar(new Lista<>());
        for (Arista a : g.aristas()) {
            int o = indice.de(a.origen());
            int d = indice.de(a.destino());
            noDirigido.obtener(o).agregar(d);
            noDirigido.obtener(d).agregar(o);
        }
        Lista<Lista<String>> componentes = new Lista<>();
        boolean[] visitado = new boolean[indice.tamano()];
        for (int inicio = 0; inicio < indice.tamano(); inicio++) {
            if (visitado[inicio]) continue;
            Lista<String> componente = new Lista<>();
            Pila<Integer> pila = new Pila<>();
            pila.apilar(inicio);
            while (!pila.estaVacia()) {
                int actual = pila.desapilar();
                if (visitado[actual]) continue;
                visitado[actual] = true;
                componente.agregar(indice.id(actual));
                for (int v : noDirigido.obtener(actual)) {
                    if (!visitado[v]) pila.apilar(v);
                }
            }
            componentes.agregar(componente);
        }
        return componentes;
    }

    /** Un ciclo dirigido (empieza y termina en el mismo nodo), o vacio. */
    public static Optional<Lista<String>> buscarCiclo(Grafo g) {
        Indice indice = new Indice(g);
        int[] estado = new int[indice.tamano()];
        Lista<String> camino = new Lista<>();
        for (Nodo n : g.nodos()) {
            if (estado[indice.de(n.id())] == SIN_VISITAR) {
                Lista<String> ciclo = explorar(g, indice, n.id(), estado, camino);
                if (ciclo != null) return Optional.of(ciclo);
            }
        }
        return Optional.empty();
    }

    private static Lista<String> explorar(Grafo g, Indice indice, String actual,
            int[] estado, Lista<String> camino) {
        estado[indice.de(actual)] = EN_PROCESO;
        camino.agregar(actual);
        for (Arista a : g.vecinos(actual)) {
            int v = indice.de(a.destino());
            if (estado[v] == EN_PROCESO) {   // volvimos a un nodo del camino actual
                Lista<String> ciclo = new Lista<>();
                int i = 0;
                while (!camino.obtener(i).equals(a.destino())) i++;
                for (; i < camino.tamano(); i++) ciclo.agregar(camino.obtener(i));
                ciclo.agregar(a.destino());
                return ciclo;
            }
            if (estado[v] == SIN_VISITAR) {
                Lista<String> ciclo = explorar(g, indice, a.destino(), estado, camino);
                if (ciclo != null) return ciclo;
            }
        }
        camino.quitarUltimo();
        estado[indice.de(actual)] = TERMINADO;
        return null;
    }
}
