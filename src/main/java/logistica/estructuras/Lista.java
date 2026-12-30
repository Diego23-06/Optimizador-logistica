package logistica.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class Lista<T> implements Iterable<T> {
    private Object[] datos = new Object[8];
    private int tamano;

    public static <T> Lista<T> de (T[] elementos) {
        Lista<T> lista = new Lista<>();
        for (T e : elementos)
            lista.agregar(e);
        return lista;
    }

    public void agregar(T elemento) {
        if (tamano == datos.length) {
            Object[] nuevo = new Object[datos.length * 2];
            for (int i = 0; i < tamano; i++)
                nuevo[i] = datos[i];
            datos = nuevo;
        }
        datos[tamano++] = elemento;
    }

    @SuppressWarnings("unchecked")
    public T obtener(int i) {
        if (i < 0 || i >= tamano)
            throw new IndexOutOfBoundsException("Indice: " + i);
        return (T) datos[i];
    }

    /** Reemplaza el elemento de la posicion i. O(1). */
    public void establecer(int i, T elemento) {
        if (i < 0 || i >= tamano)
            throw new IndexOutOfBoundsException("Indice: " + i);
        datos[i] = elemento;
    }

    public T quitarUltimo() {
        T ultimo = obtener(tamano - 1);
        datos[--tamano] = null;
        return ultimo;
    }

    public boolean contiene(T elemento) { // O(n)
        for (int i = 0; i < tamano; i++) {
            if (datos[i].equals(elemento))
                return true;
        }
        return false;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int i;

            public boolean hasNext() {
                return i < tamano;
            }

            public T next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                return obtener(i++);
            }
        };
    }

    @Override
    public boolean equals(Object otro) {
        if (!(otro instanceof Lista<?> l) || l.tamano != tamano)
            return false;
        for (int i = 0; i < tamano; i++) {
            if (!datos[i].equals(l.datos[i]))
                return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0; i < tamano; i++)
            h = 31 * h + datos[i].hashCode();
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < tamano; i++) {
            if (i > 0)
                sb.append(", ");
            sb.append(datos[i]);
        }
        return sb.append("]").toString();
    }
}
