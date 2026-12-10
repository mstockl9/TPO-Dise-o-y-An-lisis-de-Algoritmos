package model;

public class Actividad {

    public static final int ID_SEDE = 0;

    private final int id;
    private final String institucion;
    private final String localidad;
    private final String tipoActividad;
    private final int duracion;
    private final int interes;
    private final int costo;
    private final int integrantesNecesarios;
    private final FranjaHoraria franjaHoraria;
    private final boolean obligatoria;

    public Actividad(int id, String institucion, String localidad, String tipoActividad, int duracion, int interes, int costo, int integrantesNecesarios, FranjaHoraria franjaHoraria, boolean obligatoria) {
        this.id = id;
        this.institucion = institucion;
        this.localidad = localidad;
        this.tipoActividad = tipoActividad;
        this.duracion = duracion;
        this.interes = interes;
        this.costo = costo;
        this.integrantesNecesarios = integrantesNecesarios;
        this.franjaHoraria = franjaHoraria;
        this.obligatoria = obligatoria;
    }

    public Actividad() { // En caso de que se quiera crear la sede
        this.id = ID_SEDE;
        this.institucion = "Sede";
        this.localidad = "Sede";
        this.tipoActividad = "Sede";
        this.duracion = 0;
        this.interes = 0;
        this.costo = 0;
        this.integrantesNecesarios = 0;
        this.franjaHoraria = null;
        this.obligatoria = true;
    }

    public int getId() {
        return id;
    }

    public String getInstitucion() {
        return institucion;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getTipoActividad() {
        return tipoActividad;
    }

    public int getDuracion() {
        return duracion;
    }

    public int getInteres() {
        return interes;
    }

    public int getCosto() {
        return costo;
    }

    public int getIntegrantesNecesarios() {
        return integrantesNecesarios;
    }

    public FranjaHoraria getFranjaHoraria() {
        return franjaHoraria;
    }

    public boolean esObligatoria() {
        return obligatoria;
    }

    public boolean esSede() {
        return (id == ID_SEDE);
    }

}
