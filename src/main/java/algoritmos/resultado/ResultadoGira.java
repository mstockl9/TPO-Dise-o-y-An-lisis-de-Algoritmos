package algoritmos.resultado;

import model.Actividad;

import java.util.List;

public class ResultadoGira {

    private final List<Actividad> recorrido;
    private final int tiempoTotal;
    private final int costoTotal;
    private final int interesTotal;

    public ResultadoGira(List<Actividad> recorrido, int tiempoTotal, int costoTotal, int interesTotal) {
        this.recorrido = recorrido;
        this.tiempoTotal = tiempoTotal;
        this.costoTotal = costoTotal;
        this.interesTotal = interesTotal;
    }

    public List<Actividad> getRecorrido() { return recorrido; }

    public int getTiempoTotal() { return tiempoTotal; }

    public int getCostoTotal() { return costoTotal; }

    public int getInteresTotal() { return interesTotal; }

    public boolean haySolucion() { return recorrido != null; }

    @Override
    public String toString() {
        if (!haySolucion()) {
            return "No existe una planificación que cumpla con las condiciones establecidas.";
        }

        StringBuilder sb = new StringBuilder("Recorrido: ");
        for (int i = 0; i < recorrido.size(); i++) {
            Actividad a = recorrido.get(i);
            sb.append(i == 0 ? "" : " -> ").append(a.esSede() ? "Sede" : a.getInstitucion() + " (" + a.getTipoActividad() + ")");
        }

        return sb + "\nTiempo total: " + tiempoTotal + " min"
                + "\nCosto total: " + costoTotal
                + "\nInterés total: " + interesTotal;
    }
}
