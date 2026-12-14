package logistica.algoritmos;

import static org.junit.jupiter.api.Assertions.*;
import logistica.modelo.Arista;
import logistica.modelo.Grafo;
import logistica.modelo.ListaAdyacencia;
import logistica.modelo.MatrizAdyacencia;
import logistica.modelo.Nodo;
import org.junit.jupiter.api.Test;

class KruskalTest {

    private Grafo construirGrafoGenerico(Grafo g) {
        g.agregarNodo(new Nodo("A", "Nodo A", "nodo"));
        g.agregarNodo(new Nodo("B", "Nodo B", "nodo"));
        g.agregarNodo(new Nodo("C", "Nodo C", "nodo"));
        g.agregarNodo(new Nodo("D", "Nodo D", "nodo"));

        g.agregarArista(new Arista("A", "B", 12.0, 100, true));
        g.agregarArista(new Arista("B", "A", 5.0, 100, true));

        g.agregarArista(new Arista("B", "C", 4.0, 80, true));
        g.agregarArista(new Arista("A", "C", 10.0, 80, true));

        g.agregarArista(new Arista("A", "C", 1.0, 80, false));

        g.agregarArista(new Arista("C", "D", 2.0, 50, true));
        return g;
    }

    @Test
    void testConsistenciaKruskalYPrimGrafoConexo() {
        Grafo lista = construirGrafoGenerico(new ListaAdyacencia());
        Grafo matriz = construirGrafoGenerico(new MatrizAdyacencia());

        Kruskal.ResultadoMST resK = Kruskal.calcularMST(lista);
        Kruskal.ResultadoMST resP = Prim.calcularMST(matriz);

        assertEquals(4, resK.nodosEvaluados());
        assertEquals(4, resP.nodosEvaluados());
        assertEquals(3, resK.aristas().tamano());
        assertEquals(3, resP.aristas().tamano());
        assertEquals(11.0, resK.costoTotal(), 0.001);
        assertEquals(resK.costoTotal(), resP.costoTotal(), 0.001);
        assertFalse(resK.esBosque());
        assertFalse(resP.esBosque());
        assertEquals(1, resK.componentes());
        assertEquals(1, resP.componentes());
    }

    @Test
    void testBosqueYNodoAisladoEnKruskalYPrim() {
        Grafo g = new GrafoPrueba();
        g.agregarNodo(new Nodo("A", "Nodo A", "nodo"));
        g.agregarNodo(new Nodo("B", "Nodo B", "nodo"));
        g.agregarNodo(new Nodo("C", "Nodo C", "nodo"));

        g.agregarArista(new Arista("A", "B", 7.5, 100, true));

        Kruskal.ResultadoMST resK = Kruskal.calcularMST(g);
        Kruskal.ResultadoMST resP = Prim.calcularMST(g);

        assertTrue(resK.esBosque());
        assertTrue(resP.esBosque());
        assertEquals(2, resK.componentes());
        assertEquals(2, resP.componentes());
        assertEquals(7.5, resK.costoTotal(), 0.001);
        assertEquals(7.5, resP.costoTotal(), 0.001);
    }
}