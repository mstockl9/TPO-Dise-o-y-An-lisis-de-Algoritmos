package model;

public class Camino {

    private final Actividad origen;
    private final Actividad destino;
    private final int minutos;
    private final double costo;

    public Camino(Actividad origen, Actividad destino, int minutos, double costo) {

        if (minutos < 0 || costo < 0){ throw new IllegalArgumentException("El costo y el tiempo no deben ser negativos");}

        this.origen = origen;
        this.destino = destino;
        this.minutos = minutos;
        this.costo = costo;
    }

    public Actividad getOrigen() {
        return origen;
    }

    public Actividad getDestino() {
        return destino;
    }

    public int getTiempo() {
        return minutos;
    }

    public double getCosto() {
        return costo;
    }

}
