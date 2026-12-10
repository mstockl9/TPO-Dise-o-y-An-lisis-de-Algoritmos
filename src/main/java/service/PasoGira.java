package service;

import model.Actividad;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Un tramo de la gira ya planificada: el traslado hasta una institución y la actividad que se realiza ahí.
 * Si la actividad es la sede, es el regreso final y no tiene inicio ni fin.
 *
 * @param llegada          cuándo llega el equipo a la institución
 * @param inicio           cuándo empieza la actividad (después de la llegada si tuvo que esperar a que abra su franja)
 * @param costoAcumulado   gastado hasta terminar este tramo (traslados y actividades)
 */
public record PasoGira(Actividad actividad, int minutosTraslado, int costoTraslado,
                       LocalDateTime llegada, LocalDateTime inicio, LocalDateTime fin, int costoAcumulado) {

    public boolean esRegreso() { return actividad.esSede(); }

    public int minutosEspera() {
        return inicio == null ? 0 : (int) Duration.between(llegada, inicio).toMinutes();
    }
}