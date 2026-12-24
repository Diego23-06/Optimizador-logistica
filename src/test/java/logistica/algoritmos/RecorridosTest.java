package logistica.algoritmos;

import static org.junit.jupiter.api.Assertions.*;

import logistica.estructuras.Lista;
import logistica.modelo.Nodo;
import org.junit.jupiter.api.Test;

class RecorridosTest {
    private final GrafoPrueba g = GrafoPrueba.ejemplo();

    @Test void bfsIgnoraAristasCerradas() {
        assertEquals(Lista.de(new String[] {"B", "C", "P"}), BFS.rutaMenosParadas(g, "B", "P").orElseThrow());
    }

    @Test void bfsElijeMenosParadasAlAbrirAtajo() {
        g.arista("B", "P", true);
        assertEquals(Lista.de(new String[] {"B", "P"}), BFS.rutaMenosParadas(g, "B", "P").orElseThrow());
    }

    @Test void bfsSinRuta() {
        assertTrue(BFS.rutaMenosParadas(g, "B", "Y").isEmpty());
    }

    @Test void nodoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> BFS.rutaMenosParadas(g, "NO", "P"));
        assertThrows(IllegalArgumentException.class, () -> DFS.alcanzables(g, "NO"));
    }

    @Test void conectividad() {
        assertEquals(Lista.de(new String[] {"B", "C", "P"}), DFS.alcanzables(g, "B"));
        assertEquals(Lista.de(new String[] {"X", "Y", "Z"}), DFS.inalcanzables(g, "B"));
        assertEquals(Lista.de(new String[] {"Z"}), DFS.aislados(g));
        assertEquals(3, DFS.componentes(g).tamano());
    }

    @Test void detectaCiclo() {
        assertEquals(Lista.de(new String[] {"B", "C", "P", "B"}), DFS.buscarCiclo(g).orElseThrow());
    }

    @Test void sinCiclo() {
        GrafoPrueba lineal = new GrafoPrueba();
        lineal.agregarNodo(new Nodo("A", "A", "centro"));
        lineal.agregarNodo(new Nodo("B", "B", "centro"));
        lineal.arista("A", "B", true);
        assertTrue(DFS.buscarCiclo(lineal).isEmpty());
    }

    @Test void tablaRegresoSumaLosPesos() {
        Lista<Lista<FilaRegreso>> tablas = new Lista<>();
        tablas.agregar(BFS.tablaRegreso(g, "B"));
        tablas.agregar(DFS.tablaRegreso(g, "B"));
        for (Lista<FilaRegreso> filas : tablas) {
            assertEquals(3, filas.tamano());
            FilaRegreso ultima = filas.obtener(2);
            assertEquals("C", ultima.vieneDe());
            assertEquals(2.0, ultima.pesoTotal());
            assertEquals("P <-(1.0)- C <-(1.0)- B", ultima.camino());
        }
    }

    @Test void matrizDelRecorridoMarcaSoloLasAristasDelArbol() {
        // Ejemplo: B->C, C->P (B->P esta cerrada y P->B no entra al arbol)
        for (String m : new String[] {BFS.matrizRecorrido(g, "B"), DFS.matrizRecorrido(g, "B")}) {
            String[] filas = m.split("\n");
            assertEquals("B     0      1      0      0      0      0      ", filas[3]);
            assertEquals("C     0      0      1      0      0      0      ", filas[4]);
            assertEquals("P     0      0      0      0      0      0      ", filas[5]);
        }
    }
}
