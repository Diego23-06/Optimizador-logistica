package logistica.modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MatrizBinariaTest {
    @Test void marcaUnoSoloDondeHayAristaActiva() {
        MatrizAdyacencia m = new MatrizAdyacencia();
        for (String id : new String[] {"A", "B", "C"}) m.agregarNodo(new Nodo(id, id, "centro"));
        m.agregarArista(new Arista("A", "B", 4, 10, true));
        m.agregarArista(new Arista("B", "C", 2, 10, false));   // cerrada

        String[] filas = m.matrizBinaria().split("\n");
        assertEquals("A     0      1      0      ", filas[2]);
        assertEquals("B     0      0      0      ", filas[3]);
        assertEquals("C     0      0      0      ", filas[4]);
        assertTrue(m.toString().contains("(costos)"));
        assertTrue(m.toString().contains("(0 y 1)"));
    }
}
