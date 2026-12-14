package logistica.estructuras;

public class UnionFind {
    
    private final int[] padre;
    private final int[] rango;
    private int componentes;

    public UnionFind(int n) {
        this.padre = new int[n];
        this.rango = new int[n];
        this.componentes = n;
        for (int i = 0; i < n; i++) {
            padre[i] = i;
            rango[i] = 0;
        }
    }

    public int encontrar(int x) {
        if (padre[x] != x) {
            padre[x] = encontrar(padre[x]);
        }
        return padre[x];
    }

    public boolean unir(int a, int b) {
        int raizA = encontrar(a);
        int raizB = encontrar(b);
        if (raizA == raizB) {
            return false;
        }
        if (rango[raizA] < rango[raizB]) {
            padre[raizA] = raizB;
        } else if (rango[raizA] > rango[raizB]) {
            padre[raizB] = raizA;
        } else {
            padre[raizB] = raizA;
            rango[raizA]++;
        }
        componentes--;
        return true;
    }

    public boolean conectados(int a, int b) {
        return encontrar(a) == encontrar(b);
    }

    public int componentes() {
        return componentes;
    }
    
  }

