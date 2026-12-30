package logistica.algoritmos;

import static org.junit.jupiter.api.Assertions.*;

import logistica.estructuras.Lista;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.ListaAdyacencia;
import logistica.modelo.MatrizAdyacencia;
import logistica.modelo.Nodo;
import org.junit.jupiter.api.Test;

class DijkstraTest {

    private static Lista<String> l(String... ids) {
        Lista<String> lista = new Lista<>();
        for (String id : ids) lista.agregar(id);
        return lista;
    }

    /** A->B 4, A->C 2, C->B 1, B->D 5, C->D 8, A->D 1 (cerrada), D->E 3, F aislado. */
    private Grafo red(Grafo g) {
        for (String id : new String[] {"A", "B", "C", "D", "E", "F"}) {
            g.agregarNodo(new Nodo(id, id, "centro"));
        }
        g.agregarArista(new Arista("A", "B", 4, 10, true));
        g.agregarArista(new Arista("A", "C", 2, 10, true));
        g.agregarArista(new Arista("C", "B", 1, 10, true));
        g.agregarArista(new Arista("B", "D", 5, 10, true));
        g.agregarArista(new Arista("C", "D", 8, 10, true));
        g.agregarArista(new Arista("A", "D", 1, 10, false));
        g.agregarArista(new Arista("D", "E", 3, 10, true));
        return g;
    }

    private Grafo[] ambas() {
        return new Grafo[] {red(new ListaAdyacencia()), red(new MatrizAdyacencia())};
    }

    @Test void rutaDeMenorCostoNoEsLaDeMenosParadas() {
        for (Grafo g : ambas()) {
            ResultadoRuta r = Dijkstra.rutaMasCorta(g, "A", "D").orElseThrow();
            assertEquals(l("A", "C", "B", "D"), r.camino());   // BFS usa 2 paradas, Dijkstra 3
            assertEquals(8.0, r.costo());
            assertEquals(3, BFS.rutaMenosParadas(g, "A", "D").orElseThrow().tamano()); // BFS: menos paradas
        }
    }

    @Test void ignoraAristasCerradas() {
        for (Grafo g : ambas()) {
            assertEquals(8.0, Dijkstra.rutaMasCorta(g, "A", "D").orElseThrow().costo()); // no usa A->D = 1
        }
    }

    @Test void rutaLarga() {
        ResultadoRuta r = Dijkstra.rutaMasCorta(red(new ListaAdyacencia()), "A", "E").orElseThrow();
        assertEquals(l("A", "C", "B", "D", "E"), r.camino());
        assertEquals(11.0, r.costo());
    }

    @Test void sinRuta() {
        assertTrue(Dijkstra.rutaMasCorta(red(new ListaAdyacencia()), "A", "F").isEmpty());
        assertTrue(Dijkstra.rutaMasCorta(red(new ListaAdyacencia()), "E", "A").isEmpty());
    }

    @Test void origenIgualDestino() {
        ResultadoRuta r = Dijkstra.rutaMasCorta(red(new ListaAdyacencia()), "C", "C").orElseThrow();
        assertEquals(l("C"), r.camino());
        assertEquals(0.0, r.costo());
    }

    @Test void nodoInexistente() {
        Grafo g = red(new ListaAdyacencia());
        assertThrows(IllegalArgumentException.class, () -> Dijkstra.rutaMasCorta(g, "X", "A"));
        assertThrows(IllegalArgumentException.class, () -> Dijkstra.rutaMasCorta(g, "A", "X"));
    }

    @Test void rechazaCostosNegativos() {
        Grafo g = red(new ListaAdyacencia());
        g.agregarArista(new Arista("E", "A", -1, 10, true));
        assertThrows(IllegalArgumentException.class, () -> Dijkstra.rutaMasCorta(g, "A", "E"));
    }

    @Test void tablaRegresoCoincideConLaRuta() {
        Lista<FilaRegreso> filas = Dijkstra.tablaRegreso(red(new ListaAdyacencia()), "A");
        assertEquals(5, filas.tamano());                     // F no es alcanzable
        FilaRegreso d = null;
        for (FilaRegreso f : filas) if (f.nodo().equals("D")) d = f;
        assertEquals(8.0, d.pesoTotal());
        assertEquals("D <-(5.0)- B <-(1.0)- C <-(2.0)- A", d.camino());
    }
}
