package logistica.algoritmos;

import logistica.estructuras.Lista;

/** Ruta encontrada: ids de los nodos en orden y costo total. */
public record ResultadoRuta(Lista<String> camino, double costo) {}
