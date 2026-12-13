package logistica.io;

import java.io.IOException;

import logistica.modelo.Grafo;

public class CargarGrafo {

    public static void cargar(Grafo grafo, String[] rutas) throws IOException {
        if (rutas.length == 1 && rutas[0].toLowerCase().endsWith(".json")) {
            LectorJSON.cargar(rutas[0], grafo);
        } else if (rutas.length == 2 && rutas[0].toLowerCase().endsWith(".csv") && rutas[1].toLowerCase().endsWith(".csv")) {
            LectorCSV.cargar(rutas[0], rutas[1], grafo);
        } else {
            throw new IllegalArgumentException(
                    "Use un archivo .json, o dos archivos .csv (nodos y aristas)");
        }
    }
}