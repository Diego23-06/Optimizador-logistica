package logistica.algoritmos;

import static org.junit.jupiter.api.Assertions.*;
import logistica.modelo.Arista;
import logistica.modelo.Nodo;
import org.junit.jupiter.api.Test;

public class KruskalTest {

    @Test
    void testArbolExpansionMinimaCompleto() {
        GrafoPrueba g = new GrafoPrueba();
        g.agregarNodo(new Nodo("B1", "Bodega Central", "bodega"));
        g.agregarNodo(new Nodo("C1", "Centro Norte", "centro"));
        g.agregarNodo(new Nodo("C2", "Centro Sur", "centro"));
        g.agregarNodo(new Nodo("P1", "Cliente Final", "punto_entrega")); // Debe ignorarse

        // Aristas en ambos sentidos entre B1 y C1 (debe elegir la de menor costo: 5.0)
        g.agregarArista(new Arista("B1", "C1", 12.0, 100, true));
        g.agregarArista(new Arista("C1", "B1", 5.0, 100, true));

        // Conexiones hacia C2 (debe elegir 4.0 en lugar de 10.0 para evitar ciclo)
        g.agregarArista(new Arista("C1", "C2", 4.0, 80, true));
        g.agregarArista(new Arista("B1", "C2", 10.0, 80, true));

        // Arista inactiva (debe ignorarse aunque sea más barata)
        g.agregarArista(new Arista("B1", "C2", 1.0, 80, false));

        // Arista hacia punto de entrega (debe ignorarse en el MST troncal)
        g.agregarArista(new Arista("C2", "P1", 2.0, 50, true));

        Kruskal.ResultadoMST res = Kruskal.calcularRedTroncal(g);

        assertEquals(3, res.nodosTroncal());
        assertEquals(2, res.aristas().tamano());
        assertEquals(9.0, res.costoTotal(), 0.001);
        assertFalse(res.esBosque());
        assertEquals(1, res.componentes());
    }

    @Test
    void testBosqueCuandoHayNodosDesconectados() {
        GrafoPrueba g = new GrafoPrueba();
        g.agregarNodo(new Nodo("B1", "Bodega 1", "bodega"));
        g.agregarNodo(new Nodo("C1", "Centro 1", "centro"));
        g.agregarNodo(new Nodo("B2", "Bodega Aislada", "bodega")); // Sin conexión

        g.agregarArista(new Arista("B1", "C1", 7.5, 100, true));

        Kruskal.ResultadoMST res = Kruskal.calcularRedTroncal(g);

        assertEquals(3, res.nodosTroncal());
        assertEquals(1, res.aristas().tamano());
        assertEquals(7.5, res.costoTotal(), 0.001);
        assertTrue(res.esBosque());
        assertEquals(2, res.componentes());
    }

}
