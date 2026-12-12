package logistica.estructuras;

import java.util.NoSuchElementException;

/** Pila LIFO enlazada. Apilar y desapilar en O(1). */
public class Pila<T> {
    private static class Celda<T> {
        final T dato;
        final Celda<T> debajo;
        Celda(T dato, Celda<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Celda<T> cima;

    public void apilar(T dato) { cima = new Celda<>(dato, cima); }

    public T desapilar() {
        if (cima == null) throw new NoSuchElementException("Pila vacia");
        T dato = cima.dato;
        cima = cima.debajo;
        return dato;
    }

    public boolean estaVacia() { return cima == null; }
}
