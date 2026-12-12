package logistica.estructuras;

import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class EstructurasTest {
    @Test void listaCreceYQuita() {
        Lista<Integer> l = new Lista<>();
        for (int i = 0; i < 100; i++) l.agregar(i);
        assertEquals(100, l.tamano());
        assertEquals(99, l.quitarUltimo());
        assertThrows(IndexOutOfBoundsException.class, () -> l.obtener(99));
    }

    @Test void colaEsFifo() {
        Cola<String> c = new Cola<>();
        c.encolar("a");
        c.encolar("b");
        assertEquals("a", c.desencolar());
        assertEquals("b", c.desencolar());
        assertThrows(NoSuchElementException.class, c::desencolar);
    }

    @Test void pilaEsLifo() {
        Pila<String> p = new Pila<>();
        p.apilar("a");
        p.apilar("b");
        assertEquals("b", p.desapilar());
        assertEquals("a", p.desapilar());
        assertThrows(NoSuchElementException.class, p::desapilar);
    }
}
