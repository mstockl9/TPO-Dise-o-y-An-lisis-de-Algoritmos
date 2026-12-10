package model;

import java.util.ArrayList;

public class Integrante {

    private final int id;
    private final String nombre;
    private final ArrayList<String> perfiles;

    public Integrante(int id, String nombre, ArrayList<String> perfiles) {
        this.id = id;
        this.nombre = nombre;
        this.perfiles = perfiles;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<String> getPerfiles() {
        return perfiles;
    }

    public void agregarPerfil(String perfil) { perfiles.add(perfil); }

    public void eliminarPerfil(String perfil) { perfiles.remove(perfil); }
}
