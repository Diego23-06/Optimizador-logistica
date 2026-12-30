package logistica.modelo;

import static org.junit.jupiter.api.Assertions.*;

import logistica.algoritmos.Dijkstra;
import logistica.algoritmos.ResultadoRuta;
import logistica.estructuras.Lista;
import org.junit.jupiter.api.Test;

class CambiarEstadoTest {

    /** A->B 1, B->C 1 (ruta corta, costo 2) y A->C 10 (ruta alterna). */
    private Grafo red(Grafo g) {
        for (String id : new String[] {"A", "B", "C", "D"}) g.agregarNodo(new Nodo(id, id, "centro"));
        g.agregarArista(new Arista("A", "B", 1, 10, true));
        g.agregarArista(new Arista("B", "C", 1, 10, true));
        g.agregarArista(new Arista("A", "C", 10, 10, true));
        return g;
    }

    private Grafo[] ambas() {
        return new Grafo[] {red(new ListaAdyacencia()), red(new MatrizAdyacencia())};
    }

    @Test void cerrarYReabrirUnaVia() {
        for (Grafo g : ambas()) {
            assertEquals(3, g.aristas().tamano());
            assertTrue(g.cambiarEstado("B", "C", false));
            assertEquals(2, g.aristas().tamano());
            assertEquals(0, g.vecinos("B").tamano());
            assertTrue(g.cambiarEstado("B", "C", true));
            assertEquals(3, g.aristas().tamano());
        }
    }

    @Test void elCierreCambiaLaRutaOptima() {
        for (Grafo g : ambas()) {
            ResultadoRuta antes = Dijkstra.rutaMasCorta(g, "A", "C").orElseThrow();
            assertEquals(2.0, antes.costo());
            g.cambiarEstado("B", "C", false);
            ResultadoRuta despues = Dijkstra.rutaMasCorta(g, "A", "C").orElseThrow();
            assertEquals(10.0, despues.costo());
            assertEquals(2, despues.camino().tamano());          // A -> C directo
            g.cambiarEstado("A", "C", false);
            assertTrue(Dijkstra.rutaMasCorta(g, "A", "C").isEmpty());
        }
    }

    @Test void aristaInexistenteDevuelveFalse() {
        for (Grafo g : ambas()) assertFalse(g.cambiarEstado("A", "D", false));
    }

    @Test void nodoInexistenteLanzaExcepcion() {
        for (Grafo g : ambas()) {
            assertThrows(IllegalArgumentException.class, () -> g.cambiarEstado("X", "A", false));
            assertThrows(IllegalArgumentException.class, () -> g.cambiarEstado("A", "X", false));
        }
    }

    @Test void listaPermiteEstablecer() {
        Lista<String> l = new Lista<>();
        l.agregar("a");
        l.establecer(0, "b");
        assertEquals("b", l.obtener(0));
        assertThrows(IndexOutOfBoundsException.class, () -> l.establecer(1, "c"));
    }
}
