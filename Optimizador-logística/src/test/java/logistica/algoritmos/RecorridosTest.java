package logistica.algoritmos;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;

class RecorridosTest {
    private final GrafoPrueba g = GrafoPrueba.ejemplo();

    @Test void bfsIgnoraAristasCerradas() {
        assertEquals(List.of("B", "C", "P"), BFS.rutaMenosParadas(g, "B", "P").orElseThrow());
    }

    @Test void bfsElijeMenosParadasAlAbrirAtajo() {
        g.arista("B", "P", true);
        assertEquals(List.of("B", "P"), BFS.rutaMenosParadas(g, "B", "P").orElseThrow());
    }

    @Test void bfsSinRuta() {
        assertTrue(BFS.rutaMenosParadas(g, "B", "Y").isEmpty());
    }

    @Test void nodoInexistente() {
        assertThrows(IllegalArgumentException.class, () -> BFS.rutaMenosParadas(g, "NO", "P"));
        assertThrows(IllegalArgumentException.class, () -> DFS.alcanzables(g, "NO"));
    }

    @Test void conectividad() {
        assertEquals(Set.of("B", "C", "P"), DFS.alcanzables(g, "B"));
        assertEquals(Set.of("X", "Y", "Z"), DFS.inalcanzables(g, "B"));
        assertEquals(Set.of("Z"), DFS.aislados(g));
        assertEquals(3, DFS.componentes(g).size());
    }

    @Test void detectaCiclo() {
        assertEquals(List.of("B", "C", "P", "B"), DFS.buscarCiclo(g).orElseThrow());
    }

    @Test void sinCiclo() {
        GrafoPrueba lineal = new GrafoPrueba();
        for (String id : List.of("A", "B")) {
            lineal.agregarNodo(new logistica.modelo.Nodo(id, id, "centro"));
        }
        lineal.arista("A", "B", true);
        assertTrue(DFS.buscarCiclo(lineal).isEmpty());
    }
}
