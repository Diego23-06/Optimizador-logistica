package logistica.estructuras;

import java.util.NoSuchElementException;

/** Cola FIFO enlazada. Encolar y desencolar en O(1). */
public class Cola<T> {
    private static class Celda<T> {
        final T dato;
        Celda<T> sig;
        Celda(T dato) { this.dato = dato; }
    }

    private Celda<T> frente, fin;

    public void encolar(T dato) {
        Celda<T> c = new Celda<>(dato);
        if (fin == null) frente = c;
        else fin.sig = c;
        fin = c;
    }

    public T desencolar() {
        if (frente == null) throw new NoSuchElementException("Cola vacia");
        T dato = frente.dato;
        frente = frente.sig;
        if (frente == null) fin = null;
        return dato;
    }

    public boolean estaVacia() { return frente == null; }
}
