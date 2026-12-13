package logistica.modelo;

public record Arista(String origen, String destino,
        double costo, double capacidad, boolean activa) {}
