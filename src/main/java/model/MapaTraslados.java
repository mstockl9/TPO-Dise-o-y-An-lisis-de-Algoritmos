package model;

import java.util.*;

public class MapaTraslados {

    private final Map<Integer, Actividad> actividades;
    private final Map<Actividad, ArrayList<Camino>> adyacencia;

    public MapaTraslados() {
        this.actividades = new HashMap<>();
        this.adyacencia = new HashMap<>();

        Actividad sede = new Actividad();
        actividades.put(sede.getId(), sede);
        adyacencia.put(sede, new ArrayList<>());
    }

    public void agregarActividad(Actividad actividad){

        if (actividad == null){throw new IllegalArgumentException("La actividad no puede ser nula");}
        if (actividad.getId() == Actividad.ID_SEDE) { throw new IllegalArgumentException("No puede haber dos sedes en el mapa"); }
        if (actividades.containsKey(actividad.getId())){throw new IllegalArgumentException("La actividad ya existe en la gira");}

        actividades.put(actividad.getId(), actividad);
        adyacencia.put(actividad, new ArrayList<>());
    }

    public void agregarCamino(int idOrigen, int idDestino, int minutos, int costo){

        if (idOrigen == idDestino) { throw new IllegalArgumentException("No se permiten ciclos"); }
        if (minutos <= 0 || costo < 0) { throw new IllegalArgumentException("Los minutos deben ser positivos y el costo no puede ser negativo"); }
        if (!actividades.containsKey(idOrigen) || !actividades.containsKey(idDestino)){ throw new NoSuchElementException("ID inválido"); }

        Actividad origen = actividades.get(idOrigen);
        Actividad destino = actividades.get(idDestino);

        if (existeCamino(origen, destino)){ throw new IllegalArgumentException("Ya hay un camino"); }

        Camino camino = new Camino(origen, destino, minutos, costo);

        adyacencia.get(origen).add(camino);
    }

    public void eliminarActividad(int idActividad){

        Actividad actividad = actividades.get(idActividad);
        if (actividad == null){ throw new NoSuchElementException("No existe una actividad con id " + idActividad); }

        for (ArrayList<Camino> salientes : adyacencia.values()) {
            salientes.removeIf(camino -> camino.getDestino().equals(actividad));
        }

        adyacencia.remove(actividad);
        actividades.remove(idActividad);
    }

    public void eliminarCamino(int idOrigen, int idDestino){

        Actividad origen = actividades.get(idOrigen);
        Actividad destino = actividades.get(idDestino);

        if (origen == null){ throw new NoSuchElementException("No existe una actividad con id " + idOrigen); }
        if (destino == null){ throw new NoSuchElementException("No existe una actividad con id " + idDestino); }

        boolean eliminado = adyacencia.get(origen).removeIf(camino -> camino.getDestino().equals(destino));
        if (!eliminado){
            throw new NoSuchElementException("No hay un camino desde " + origen.getInstitucion() + " hasta " + destino.getInstitucion());
        }
    }

    private boolean existeCamino(Actividad origen, Actividad destino){
        ArrayList<Camino> caminos = adyacencia.get(origen);

        for (Camino camino : caminos) {
            if (camino.getDestino().equals(destino)){
                return true;
            }
        }

        return false;
    }

    public List<Camino> getCaminosSalientes(Actividad actividad) {

        if (actividad == null) { throw new IllegalArgumentException("La actividad no puede ser nula"); }

        return Collections.unmodifiableList(adyacencia.getOrDefault(actividad, new ArrayList<>()));
    }

    public Camino getCamino(Actividad origen, Actividad destino) {

        if (origen == null || destino == null) { throw new IllegalArgumentException("El origen o el destino no pueden ser nulos"); }

        for (Camino c : getCaminosSalientes(origen)) {
            if (c.getDestino().equals(destino)) { return c; }
        }

        return null;
    }

    public Actividad getActividad(int idActividad) {
        return actividades.getOrDefault(idActividad, null);
    }

    public List<Actividad> getActividades() {
        List<Actividad> listaActividades = new ArrayList<>(actividades.values());
        listaActividades.sort(Comparator.comparingInt(Actividad::getId)); // Ordena las actividades por ID

        return listaActividades;
    }

    public Actividad getSede() {
        return getActividad(0);
    }
}
