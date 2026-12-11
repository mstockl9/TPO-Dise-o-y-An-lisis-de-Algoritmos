package algoritmos;

import algoritmos.resultado.ResultadoGira;
import model.Actividad;
import model.Camino;
import model.FranjaHoraria;
import model.Integrante;
import model.MapaTraslados;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class PlanificacionGira {

    private static final int SIN_SOLUCION = -1;
    private static final int SIN_LIMITE = Integer.MAX_VALUE;

    static class Estado implements Comparable<Estado> {

        final List<Actividad> recorrido;
        final Set<Actividad> visitadas;
        Actividad actual;
        int tiempoAcumulado;
        int costoAcumulado;
        int puntajeAcumulado;
        int cantObligatoriasVisitadas;
        Camino retorno; // Camino directo de la actividad actual a la sede
        int cotaSuperior;

        Estado(Actividad sede) { // Empieza en la sede
            this.recorrido = new ArrayList<>();
            this.visitadas = new HashSet<>();
            this.actual = sede;
        }

        Estado(Estado anterior) { // Copia de la anterior a la que después se le agrega la nueva actividad
            this.recorrido = new ArrayList<>(anterior.recorrido);
            this.visitadas = new HashSet<>(anterior.visitadas);
            this.actual = anterior.actual;
            this.tiempoAcumulado = anterior.tiempoAcumulado;
            this.costoAcumulado = anterior.costoAcumulado;
            this.puntajeAcumulado = anterior.puntajeAcumulado;
            this.cantObligatoriasVisitadas = anterior.cantObligatoriasVisitadas;
            this.retorno = anterior.retorno;
            this.cotaSuperior = anterior.cotaSuperior;
        }

        @Override
        public int compareTo(Estado otro) {
            int porCota = Integer.compare(otro.cotaSuperior, cotaSuperior);

            return porCota != 0 ? porCota : Integer.compare(otro.recorrido.size(), recorrido.size());
        }
    }

    private final MapaTraslados mapa;
    private final Actividad sede;
    private final int presupuestoMax;
    private final int tiempoMax;

    private final Set<Actividad> habilitadas = new HashSet<>();
    private final List<Actividad> obligatorias = new ArrayList<>();
    private final Map<Actividad, Integer> ventanaIni = new HashMap<>(); // Del inicio de la gira hasta el inicio de la actividad
    private final Map<Actividad, Integer> ventanaFin = new HashMap<>(); // Del inicio de la gira hasta el fin de la actividad
    private final Map<Actividad, Integer> entradaTiempo = new HashMap<>(); // Menor tiempo posible a la actividad
    private final Map<Actividad, Integer> entradaCosto = new HashMap<>(); // Menor costo posible a la actividad
    private final Map<Actividad, Integer> pesoTiempo = new HashMap<>(); // Menor tiempo sumado la duración de la actividad
    private final Map<Actividad, Integer> pesoCosto = new HashMap<>(); // Menor costo sumado el costo de la actividad
    private final List<Actividad> ordenPorTiempo = new ArrayList<>();
    private final List<Actividad> ordenPorCosto = new ArrayList<>();

    private PlanificacionGira(MapaTraslados mapa, Integrante[] integrantes, int presupuestoMax, int tiempoMax, LocalDateTime inicioGira) {
        this.mapa = mapa;
        this.sede = mapa.getSede();
        this.presupuestoMax = presupuestoMax;
        this.tiempoMax = tiempoMax;

        List<Actividad> todas = mapa.getActividades();

        for (Actividad a : todas) {
            entradaTiempo.put(a, SIN_LIMITE);
            entradaCosto.put(a, SIN_LIMITE);
        }
        for (Actividad origen : todas) {
            for (Camino c : mapa.getCaminosSalientes(origen)) {
                Actividad destino = c.getDestino();
                entradaTiempo.put(destino, Math.min(entradaTiempo.get(destino), c.getTiempo()));
                entradaCosto.put(destino, Math.min(entradaCosto.get(destino), c.getCosto()));
            }
        }

        for (Actividad a : todas) {
            if (a.esSede()) { continue; }

            if (cantIntegrantesConPerfil(integrantes, a.getTipoActividad()) >= a.getIntegrantesNecesarios() && entradaTiempo.get(a) != SIN_LIMITE) {
                habilitadas.add(a); // Habilita si alcanzan los integrantes y sus perfiles para la actividad
                pesoTiempo.put(a, entradaTiempo.get(a) + a.getDuracion());
                pesoCosto.put(a, entradaCosto.get(a) + a.getCosto());
            }

            if (a.esObligatoria()) { obligatorias.add(a); }

            FranjaHoraria franja = a.getFranjaHoraria();
            ventanaIni.put(a, franja == null ? 0 : (int) Duration.between(inicioGira, franja.getHoraInicio()).toMinutes());
            ventanaFin.put(a, franja == null ? SIN_LIMITE : (int) Duration.between(inicioGira, franja.getHoraFin()).toMinutes());

        }

        ordenPorTiempo.addAll(habilitadas);
        ordenPorCosto.addAll(habilitadas);

        ordenPorTiempo.sort((a, b) -> Integer.compare(b.getInteres() * pesoTiempo.get(a), a.getInteres() * pesoTiempo.get(b)));
        ordenPorCosto.sort((a, b) -> Integer.compare(b.getInteres() * pesoCosto.get(a), a.getInteres() * pesoCosto.get(b)));
    }

    private static int cantIntegrantesConPerfil(Integrante[] integrantes, String perfil) {
        int cant = 0;
        for (Integrante integrante : integrantes) {
            if (integrante.getPerfiles().contains(perfil)) { cant++; }
        }
        return cant;
    }

    private boolean hayPosibilidadDeGira() {
        if (habilitadas.isEmpty()) { return false; } // No hay actividades alcanzables o que los integrantes puedan realizar
        if (entradaTiempo.get(sede) == SIN_LIMITE) { return false; } // Nadie puede volver a la sede
        for (Actividad o : obligatorias) {
            if (!habilitadas.contains(o)) { return false; } // Hay alguna actividad obligatoria sin perfiles o inalcanzable
        }
        return true;
    }

    public static ResultadoGira resolver(MapaTraslados mapaTraslados, Integrante[] integrantes, int presupuestoMax, int tiempoMax, LocalDateTime inicioGira) {

        if (mapaTraslados == null || integrantes == null || integrantes.length == 0 || presupuestoMax <= 0 || tiempoMax <= 0 || inicioGira == null) {
            return new ResultadoGira(null, 0, 0, 0);
        }

        PlanificacionGira problema = new PlanificacionGira(mapaTraslados, integrantes, presupuestoMax, tiempoMax, inicioGira);

        if (!problema.hayPosibilidadDeGira()) { return new ResultadoGira(null, 0, 0, 0); }

        return problema.branchAndBound();
    }

    private ResultadoGira branchAndBound() {

        Estado mejor = solucionGreedy();
        int interesMaximo = (mejor == null) ? SIN_SOLUCION : mejor.puntajeAcumulado;

        Estado raiz = new Estado(sede);
        raiz.cotaSuperior = calcularCotaSuperior(raiz);

        PriorityQueue<Estado> vivos = new PriorityQueue<>();
        if (obligatoriasAlcanzables(raiz)) { vivos.add(raiz); }

        while (!vivos.isEmpty()) {
            Estado actual = vivos.poll();

            if (actual.cotaSuperior <= interesMaximo) { break; }

            for (Camino camino : mapa.getCaminosSalientes(actual.actual)) {
                Estado hijo = extender(actual, camino); // Devuelve null si podó algo por infactibilidad

                if (hijo == null) { continue; }

                if (esGiraCompleta(hijo) && hijo.puntajeAcumulado > interesMaximo) {
                    mejor = hijo;
                    interesMaximo = hijo.puntajeAcumulado;
                }

                if (hijo.cotaSuperior > interesMaximo) { vivos.add(hijo); } // Si no es mayor se poda por cota y no se agrega a la cola prioridad
            }
        }

        return armarResultado(mejor);
    }

    private Estado extender(Estado padre, Camino camino) {
        Actividad destino = camino.getDestino();

        if (destino.esSede() || padre.visitadas.contains(destino) || !habilitadas.contains(destino)) { return null; } // Si es sede, ya está visitado o no está habilitada

        int llegada = padre.tiempoAcumulado + camino.getTiempo();
        int fin = Math.max(llegada, ventanaIni.get(destino)) + destino.getDuracion();

        if (fin > ventanaFin.get(destino)) { return null; } // Si no alcanza la franja horaria

        int costo = padre.costoAcumulado + camino.getCosto() + destino.getCosto();

        if (fin + entradaTiempo.get(sede) > tiempoMax || costo + entradaCosto.get(sede) > presupuestoMax) { return null; } // Si no alcanza el tiempo o el presupuesto (incluido la sede)

        Estado hijo = new Estado(padre);
        hijo.recorrido.add(destino);
        hijo.visitadas.add(destino);
        hijo.actual = destino;
        hijo.tiempoAcumulado = fin;
        hijo.costoAcumulado = costo;
        hijo.puntajeAcumulado = padre.puntajeAcumulado + destino.getInteres();
        hijo.retorno = mapa.getCamino(destino, sede);
        if (destino.esObligatoria()) { hijo.cantObligatoriasVisitadas++; }

        if (!obligatoriasAlcanzables(hijo)) { return null; }

        hijo.cotaSuperior = calcularCotaSuperior(hijo);
        return hijo;
    }

    private boolean obligatoriasAlcanzables(Estado e) {
        int tiempoMin = entradaTiempo.get(sede);
        int costoMin = entradaCosto.get(sede);

        for (Actividad o : obligatorias) {
            if (e.visitadas.contains(o)) { continue; }

            int llegadaMin = e.tiempoAcumulado + entradaTiempo.get(o);
            if (Math.max(llegadaMin, ventanaIni.get(o)) + o.getDuracion() > ventanaFin.get(o)) { return false; }

            tiempoMin += pesoTiempo.get(o);
            costoMin += pesoCosto.get(o);
        }

        return e.tiempoAcumulado + tiempoMin <= tiempoMax && e.costoAcumulado + costoMin <= presupuestoMax;
    }

    private boolean esGiraCompleta(Estado e) {
        return !e.recorrido.isEmpty() && e.cantObligatoriasVisitadas == obligatorias.size() && puedeVolver(e);
    }

    private boolean puedeVolver(Estado e) {
        return e.retorno != null && e.tiempoAcumulado + e.retorno.getTiempo() <= tiempoMax && e.costoAcumulado + e.retorno.getCosto() <= presupuestoMax;
    }

    private int calcularCotaSuperior(Estado e) {
        int tiempoRestante = tiempoMax - e.tiempoAcumulado - entradaTiempo.get(sede); // Incluido lo que tarda en volver a la sede
        int costoRestante = presupuestoMax - e.costoAcumulado - entradaCosto.get(sede);

        int porTiempo = mochilaFraccionaria(e, ordenPorTiempo, pesoTiempo, tiempoRestante);
        int porCosto = mochilaFraccionaria(e, ordenPorCosto, pesoCosto, costoRestante);

        return e.puntajeAcumulado + Math.min(porTiempo, porCosto);
    }

    private int mochilaFraccionaria(Estado e, List<Actividad> orden, Map<Actividad, Integer> peso, int capacidad) {
        int total = 0;
        capacidad = Math.max(0, capacidad); // Puede llegar siendo negativo

        for (Actividad a : orden) {
            if (e.visitadas.contains(a)) { continue; }

            int llegadaMin = e.tiempoAcumulado + entradaTiempo.get(a);
            if (Math.max(llegadaMin, ventanaIni.get(a)) + a.getDuracion() > ventanaFin.get(a)) { continue; }

            int p = peso.get(a);
            if (p <= capacidad) {
                total += a.getInteres();
                capacidad -= p;
            } else {
                total += a.getInteres() * capacidad / p; // Redondea para abajo
                break;
            }
        }

        return total;
    }

    private Estado solucionGreedy() {
        Estado actual = new Estado(sede);
        Estado elegido = actual;
        if (!obligatoriasAlcanzables(actual)) { return null; }

        while (elegido != null) {
            boolean hayObligatoriasPendientes = actual.cantObligatoriasVisitadas < obligatorias.size();

            Estado mejorObligatoria = null; // Hijo que es una obligatoria: el de menor tiempo insumido
            Estado mejorOtro = null;        // Con pendientes: el de menor costo. Sin pendientes: el de mayor interés/tiempo
            int menorTiempo = 0;
            double mejorRentabilidad = 0;
            int menorCosto = 0;

            for (Camino camino : mapa.getCaminosSalientes(actual.actual)) {
                Estado hijo = extender(actual, camino);
                if (hijo == null) { continue; }

                int tiempoInsumido = hijo.tiempoAcumulado - actual.tiempoAcumulado;

                if (!hayObligatoriasPendientes) { // Si no quedan obligatorias agarra el camino de mayor rentabilidad interes/tiempo
                    if (!puedeVolver(hijo)) { continue; }

                    double rentabilidad = (double) camino.getDestino().getInteres() / tiempoInsumido;
                    if (mejorOtro == null || rentabilidad > mejorRentabilidad) {
                        mejorOtro = hijo;
                        mejorRentabilidad = rentabilidad;
                    }

                } else if (camino.getDestino().esObligatoria()) { // Si quedan obligatorias agarra la obligatoria adyacente de menor tiempo
                    if (mejorObligatoria == null || tiempoInsumido < menorTiempo) {
                        mejorObligatoria = hijo;
                        menorTiempo = tiempoInsumido;
                    }

                } else { // Si quedan obligatorias y no hay obligatorias adyacentes agarra el camino de menor costo
                    int costoInsumido = hijo.costoAcumulado - actual.costoAcumulado;
                    if (mejorOtro == null || costoInsumido < menorCosto) {
                        mejorOtro = hijo;
                        menorCosto = costoInsumido;
                    }
                }
            }

            elegido = (mejorObligatoria != null) ? mejorObligatoria : mejorOtro;
            if (elegido != null) { actual = elegido; }
        }

        return esGiraCompleta(actual) ? actual : null;
    }

    private ResultadoGira armarResultado(Estado mejor) {
        if (mejor == null) { return new ResultadoGira(null, 0, 0, 0); }

        List<Actividad> recorrido = new ArrayList<>();
        recorrido.add(sede);
        recorrido.addAll(mejor.recorrido);
        recorrido.add(sede);

        int tiempoTotal = mejor.tiempoAcumulado + mejor.retorno.getTiempo();
        int costoTotal = mejor.costoAcumulado + mejor.retorno.getCosto();

        return new ResultadoGira(Collections.unmodifiableList(recorrido), tiempoTotal, costoTotal, mejor.puntajeAcumulado);
    }

}