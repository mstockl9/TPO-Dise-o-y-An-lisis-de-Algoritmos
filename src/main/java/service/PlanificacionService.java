
package service;

import algoritmos.PlanificacionGira;
import algoritmos.resultado.ResultadoGira;
import datos.Plataforma;
import model.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlanificacionService {

    private final Plataforma plataforma;

    public PlanificacionService(Plataforma plataforma) { this.plataforma = plataforma; }

    public ResultadoGira planificarGira(int presupuestoMax, int tiempoMax, LocalDateTime inicioGira) {

        if (presupuestoMax <= 0 || tiempoMax <= 0) { throw new IllegalArgumentException("Los criterios de planificación son inválidos."); }
        if (inicioGira == null) { throw new IllegalArgumentException("La hora de inicio no puede ser nula."); }

        if (plataforma.getActividades().size() <= 1) { throw new IllegalArgumentException("No hay actividades cargadas (solo existe la sede)"); }
        if (plataforma.getIntegrantes().isEmpty()) { throw new IllegalArgumentException("No hay integrantes en el equipo universitario"); }

        MapaTraslados mapaTraslados = plataforma.getTraslados();
        Integrante[] integrantes = plataforma.getIntegrantes().toArray(new Integrante[0]);

        return PlanificacionGira.resolver(mapaTraslados, integrantes, presupuestoMax, tiempoMax, inicioGira);
    }

    public List<PasoGira> detallarRecorrido(ResultadoGira resultado, LocalDateTime inicioGira) {
        if (resultado == null || !resultado.haySolucion()) { throw new IllegalArgumentException("No hay un recorrido para detallar"); }
        if (inicioGira == null) { throw new IllegalArgumentException("La hora de inicio no puede ser nula."); }

        MapaTraslados mapa = plataforma.getTraslados();
        List<Actividad> recorrido = resultado.getRecorrido();
        List<PasoGira> pasos = new ArrayList<>();

        LocalDateTime reloj = inicioGira;
        int costoAcumulado = 0;

        for (int i = 1; i < recorrido.size(); i++) {
            Actividad destino = recorrido.get(i);
            Camino camino = mapa.getCamino(recorrido.get(i - 1), destino);
            if (camino == null) { throw new IllegalStateException("El mapa cambió después de planificar la gira"); }

            LocalDateTime llegada = reloj.plusMinutes(camino.getTiempo());
            costoAcumulado += camino.getCosto();

            if (destino.esSede()) {
                pasos.add(new PasoGira(destino, camino.getTiempo(), camino.getCosto(), llegada, null, null, costoAcumulado));
                break;
            }

            LocalDateTime inicio = llegada;
            FranjaHoraria franja = destino.getFranjaHoraria();
            if (franja != null && inicio.isBefore(franja.getHoraInicio())) { inicio = franja.getHoraInicio(); } // Espera a que abra

            LocalDateTime fin = inicio.plusMinutes(destino.getDuracion());
            costoAcumulado += destino.getCosto();

            pasos.add(new PasoGira(destino, camino.getTiempo(), camino.getCosto(), llegada, inicio, fin, costoAcumulado));
            reloj = fin;
        }

        return pasos;
    }

    public List<Actividad> listarActividades() { return plataforma.getActividades(); }

    public List<Camino> listarCaminos() { return plataforma.getCaminos(); }

    public List<Integrante> listarIntegrantes() { return plataforma.getIntegrantes(); }

    public synchronized Actividad agregarActividad(String institucion, String localidad, String tipoActividad, int duracion, int interes, int costo, int integrantesNecesarios, FranjaHoraria franjaHoraria, boolean obligatoria) {
        if (institucion == null || institucion.isBlank()) { throw new IllegalArgumentException("La institución no puede estar vacía"); }
        if (localidad == null || localidad.isBlank()) { throw new IllegalArgumentException("La localidad no puede estar vacía"); }
        if (franjaHoraria != null) {
            if (!franjaHoraria.getHoraFin().isAfter(franjaHoraria.getHoraInicio())) {
                throw new IllegalArgumentException("La franja horaria tiene que terminar después de empezar");
            }
            if (Duration.between(franjaHoraria.getHoraInicio(), franjaHoraria.getHoraFin()).toMinutes() < duracion) {
                throw new IllegalArgumentException("La franja horaria es más corta que la duración de la actividad");
            }
        }
        return plataforma.agregarActividad(institucion.strip(), localidad.strip(), tipoActividad, duracion, interes, costo, integrantesNecesarios, franjaHoraria, obligatoria);
    }

    public synchronized void eliminarActividad(int idActividad) {
        plataforma.eliminarActividad(idActividad);
    }

    public synchronized Camino agregarCamino(int idOrigen, int idDestino, int minutos, int costo) {
        return plataforma.agregarCamino(idOrigen, idDestino, minutos, costo);
    }

    public synchronized void eliminarCamino(int idOrigen, int idDestino) {
        plataforma.eliminarCamino(idOrigen, idDestino);
    }

    public synchronized Integrante agregarIntegrante(String nombre) {
        if (nombre == null || nombre.isBlank()) { throw new IllegalArgumentException("El nombre no puede estar vacío"); }
        return plataforma.agregarIntegrante(nombre.strip());
    }

    public synchronized void eliminarIntegrante(int idIntegrante) {
        plataforma.eliminarIntegrante(idIntegrante);
    }

    public synchronized String agregarPerfil(int idIntegrante, String tipoActividad) {
        return plataforma.agregarPerfil(idIntegrante, tipoActividad);
    }

    public synchronized void eliminarPerfil(int idIntegrante, String tipoActividad) {
        plataforma.eliminarPerfil(idIntegrante, tipoActividad);
    }

}
