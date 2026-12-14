package logistica.estructuras;

import logistica.modelo.Arista;



public class MinHeap {
private Arista[] datos;
    private int tamano;

    public MinHeap() {
        this.datos = new Arista[16];
        this.tamano = 0;
    }

    public boolean estaVacio() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    public void insertar(Arista arista) {
        if (tamano == datos.length) {
            Arista[] nuevo = new Arista[datos.length * 2];
            System.arraycopy(datos, 0, nuevo, 0, tamano);
            datos = nuevo;
        }
        datos[tamano] = arista;
        subir(tamano);
        tamano++;
    }

    public Arista extraerMinimo() {
        if (tamano == 0) {
            return null;
        }
        Arista min = datos[0];
        tamano--;
        datos[0] = datos[tamano];
        datos[tamano] = null;
        if (tamano > 0) {
            bajar(0);
        }
        return min;
    }

    private void subir(int idx) {
        while (idx > 0) {
            int padre = (idx - 1) / 2;
            if (datos[idx].costo() < datos[padre].costo()) {
                intercambiar(idx, padre);
                idx = padre;
            } else {
                break;
            }
        }
    }

    private void bajar(int idx) {
        while (true) {
            int izq = 2 * idx + 1;
            int der = 2 * idx + 2;
            int menor = idx;

            if (izq < tamano && datos[izq].costo() < datos[menor].costo()) {
                menor = izq;
            }
            if (der < tamano && datos[der].costo() < datos[menor].costo()) {
                menor = der;
            }
            if (menor != idx) {
                intercambiar(idx, menor);
                idx = menor;
            } else {
                break;
            }
        }
    }

    private void intercambiar(int i, int j) {
        Arista tmp = datos[i];
        datos[i] = datos[j];
        datos[j] = tmp;
    }
}
