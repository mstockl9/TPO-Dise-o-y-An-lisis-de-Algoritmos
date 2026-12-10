package view;

import algoritmos.AsignacionModeradores;
import algoritmos.resultado.CadenaDifusion;
import algoritmos.resultado.ResultadoBacktracking;
import algoritmos.resultado.ResultadoGira;
import datos.DatosDemo;
import datos.Plataforma;
import model.Actividad;
import model.Asignacion;
import model.Camino;
import model.Comunidad;
import model.FranjaHoraria;
import model.Iniciativa;
import model.Integrante;
import model.Moderador;
import model.PlanAsignacion;
import model.Publicacion;
import model.Usuario;
import model.Vinculo;
import service.AsignacionService;
import service.CadenasAlternativasService;
import service.ConsultaDifusion;
import service.ConsultasDifusionService;
import service.DatosService;
import service.DifusionService;
import service.IniciativasService;
import service.MuroService;
import service.PasoGira;
import service.PlanificacionService;
import service.RedService;
import service.ResultadoDifusion;
import service.SeleccionIniciativas;
import service.TablaDifusion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menú de consola. Usa los mismos services que la web, así que los resultados
 * salen de los mismos algoritmos y sobre los mismos datos de demo.
 */
public class MenuConsola {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int PRESUPUESTO_POR_DEFECTO = 50;
    private static final int TIEMPO_MAXIMO_POR_DEFECTO = 30;
    private static final int INTERMEDIARIOS_POR_DEFECTO = 3;
    private static final int PRESUPUESTO_GIRA_POR_DEFECTO = 250;
    private static final int TIEMPO_GIRA_POR_DEFECTO = 480;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FORMATO_HORA_LECTURA = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Plataforma plataforma = new Plataforma();
    private static final DatosService datosService = new DatosService(plataforma, new DatosDemo());
    private static final RedService redService = new RedService(plataforma);
    private static final MuroService muroService = new MuroService(plataforma);
    private static final DifusionService difusionService = new DifusionService(plataforma);
    private static final IniciativasService iniciativasService = new IniciativasService(plataforma);
    private static final ConsultasDifusionService consultasService = new ConsultasDifusionService(plataforma);
    private static final CadenasAlternativasService cadenasService = new CadenasAlternativasService(plataforma);
    private static final AsignacionService asignacionService = new AsignacionService(plataforma);
    private static final PlanificacionService planificacionService = new PlanificacionService(plataforma);

    private static boolean datosCargados = false;

    public static void main(String[] args) {
        int opcion = -1;

        do {
            mostrarMenu();
            try {
                opcion = leerEntero("Opción: ");
                System.out.println();

                switch (opcion) {
                    case 1 -> cargarDatosDePrueba();
                    case 2 -> { if (hayDatos()) mostrarMuro("MURO: de la más reciente a la más antigua",
                            muroService.listar(MuroService.ORDEN_FECHA)); }
                    case 3 -> { if (hayDatos()) mostrarMuro("MURO: de la más relevante a la menos relevante",
                            muroService.listar(MuroService.ORDEN_RELEVANCIA)); }
                    case 4 -> { if (hayDatos()) mostrarUsuariosYVinculos(); }
                    case 5 -> { if (hayDatos()) mostrarCadenaMasRapida(); }
                    case 6 -> { if (hayDatos()) mostrarSeleccionIniciativas(); }
                    case 7 -> { if (hayDatos()) mostrarTablaDeTiempos(); }
                    case 8 -> { if (hayDatos()) consultarPar(); }
                    case 9 -> { if (hayDatos()) mostrarCadenasAlternativas(); }
                    case 10 -> { if (hayDatos()) mostrarAsignacionModeradores(); }
                    case 11 -> planificarGira();
                    case 12 -> verDatosGira();
                    case 13 -> menuDatosGira();
                    case 0 -> System.out.println("¡Hasta luego!");
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                opcion = 0; // se cerró la entrada estándar
            }
        } while (opcion != 0);
    }

    // ------------------------------------------------------------------
    // Menú
    // ------------------------------------------------------------------

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("=========== PLATAFORMA UNIVERSITARIA ===========");
        System.out.println(" 1. Cargar datos de prueba");
        System.out.println(" 2. Muro: publicaciones más recientes");
        System.out.println(" 3. Muro: publicaciones más relevantes");
        System.out.println(" 4. Ver usuarios y vínculos");
        System.out.println(" 5. Cadena de difusión más rápida");
        System.out.println(" 6. Selección de iniciativas a financiar");
        System.out.println(" 7. Tiempos mínimos entre todos los usuarios");
        System.out.println(" 8. Consultar difusión entre dos usuarios (precalculada)");
        System.out.println(" 9. Cadenas alternativas de difusión");
        System.out.println("10. Asignación de moderadores");
        System.out.println("11. Planificación de la gira universitaria");
        System.out.println("12. Ver datos de la gira (actividades, caminos y equipo)");
        System.out.println("13. Modificar datos de la gira (altas y bajas)");
        System.out.println(" 0. Salir");
        System.out.println("================================================");
    }

    private static boolean hayDatos() {
        if (!datosCargados) {
            System.out.println("Primero cargá los datos de prueba (opción 1).");
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Datos de prueba (los mismos de la web: datos.DatosDemo)
    // ------------------------------------------------------------------

    private static void cargarDatosDePrueba() {
        datosService.cargarDemo();
        datosCargados = true;

        System.out.println("Datos de prueba cargados:");
        System.out.println(" - " + redService.listarUsuarios().size() + " usuarios y "
                + redService.listarVinculos().size() + " vínculos");
        System.out.println(" - " + muroService.listar(MuroService.ORDEN_FECHA).size() + " publicaciones");
        System.out.println(" - " + iniciativasService.listar().size() + " iniciativas (presupuesto sugerido: "
                + PRESUPUESTO_POR_DEFECTO + ")");
        System.out.println(" - " + asignacionService.listarModeradores().size() + " moderadores y "
                + asignacionService.listarComunidades().size() + " comunidades");
        System.out.println(" - " + (planificacionService.listarActividades().size() - 1) + " actividades, "
                + planificacionService.listarCaminos().size() + " caminos y "
                + planificacionService.listarIntegrantes().size() + " integrantes para la gira");
    }

    // ------------------------------------------------------------------
    // Muro de publicaciones
    // ------------------------------------------------------------------

    private static void mostrarMuro(String titulo, List<Publicacion> ordenadas) {
        System.out.println("--- " + titulo + " ---");
        System.out.printf("%-4s %-8s %-17s %-10s %-11s %s%n",
                "ID", "Autor", "Fecha y hora", "Reacciones", "Comentarios", "Relevancia");
        for (Publicacion p : ordenadas) {
            System.out.printf("%-4d %-8s %-17s %-10d %-11d %d%n",
                    p.getId(), p.getAutor(), p.getFechaHora().format(FORMATO_FECHA),
                    p.getReacciones(), p.getComentarios(), p.getRelevancia());
        }
        System.out.println("(relevancia = reacciones + 3 * comentarios)");
    }

    // ------------------------------------------------------------------
    // Usuarios y vínculos
    // ------------------------------------------------------------------

    private static void mostrarUsuariosYVinculos() {
        System.out.println("--- USUARIOS ---");
        for (Usuario u : redService.listarUsuarios()) {
            System.out.println(u);
        }
        System.out.println();
        System.out.println("--- VÍNCULOS (sentido de transmisión y tiempo) ---");
        for (Vinculo v : redService.listarVinculos()) {
            System.out.println(v);
        }
    }

    // ------------------------------------------------------------------
    // Cadena de difusión más rápida (Dijkstra)
    // ------------------------------------------------------------------

    private static void mostrarCadenaMasRapida() {
        System.out.println("Usuarios disponibles:");
        for (Usuario u : redService.listarUsuarios()) {
            System.out.println("  " + u);
        }

        int idOrigen = leerEntero("ID del usuario de origen: ");
        int idDestino = leerEntero("ID del usuario de destino: ");

        ResultadoDifusion resultado = difusionService.calcular(idOrigen, idDestino);

        System.out.println();
        System.out.println("--- Decisiones tomadas durante el cálculo ---");
        for (String paso : resultado.decisiones()) {
            System.out.println(paso);
        }

        System.out.println();
        System.out.println("--- Resultado ---");
        if (!resultado.alcanzable()) {
            System.out.println("El destino no es alcanzable desde " + resultado.origen() + ".");
            return;
        }

        System.out.println("Usuarios de la cadena: " + resultado.cadena());
        System.out.println("Tiempo total estimado: " + resultado.tiempoTotal() + " min");
    }

    // ------------------------------------------------------------------
    // Selección de iniciativas
    // ------------------------------------------------------------------

    private static void mostrarSeleccionIniciativas() {
        int presupuesto = leerEnteroConDefecto("Presupuesto disponible (Enter = "
                + PRESUPUESTO_POR_DEFECTO + "): ", PRESUPUESTO_POR_DEFECTO);

        SeleccionIniciativas seleccion = iniciativasService.seleccionar(presupuesto);

        System.out.println();
        System.out.println("--- Iniciativas disponibles ---");
        for (Iniciativa i : iniciativasService.listar()) {
            System.out.println(i);
        }

        System.out.println();
        System.out.println("--- Iniciativas seleccionadas (presupuesto: " + presupuesto + ") ---");
        if (seleccion.seleccionadas().isEmpty()) {
            System.out.println("Ninguna iniciativa entra en el presupuesto.");
        }
        for (Iniciativa i : seleccion.seleccionadas()) {
            System.out.println(i);
        }

        System.out.println();
        System.out.println("Costo total:           " + seleccion.costoTotal());
        System.out.println("Impacto obtenido:      " + seleccion.impactoTotal());
        System.out.println("Presupuesto restante:  " + seleccion.restante());
    }

    // ------------------------------------------------------------------
    // Consultas de difusión entre todos los usuarios (Floyd)
    // ------------------------------------------------------------------

    private static void mostrarTablaDeTiempos() {
        boolean recalcular = !consultasService.estaActualizado();
        TablaDifusion tabla = consultasService.tablaDeTiempos();
        List<Usuario> usuarios = tabla.usuarios();

        System.out.println("--- Tiempo mínimo de difusión en minutos (fila: origen, columna: destino) ---");
        System.out.printf("%-9s", "");
        for (Usuario u : usuarios) {
            System.out.printf("%8s", recortar(u.getNombre(), 7));
        }
        System.out.println();

        for (int i = 0; i < usuarios.size(); i++) {
            System.out.printf("%-9s", recortar(usuarios.get(i).getNombre(), 8));
            for (int j = 0; j < usuarios.size(); j++) {
                Integer tiempo = tabla.tiempos()[i][j];
                System.out.printf("%8s", tiempo == null ? "-" : tiempo);
            }
            System.out.println();
        }
        System.out.println("(- = no existe una cadena de difusión entre ese par)");
        System.out.println(recalcular
                ? "Floyd se calculó ahora sobre la red actual; las próximas consultas lo reutilizan."
                : "Floyd ya estaba calculado: la tabla sale de las matrices guardadas, sin recalcular.");
    }

    private static void consultarPar() {
        mostrarUsuariosDisponibles();
        boolean recalcular = !consultasService.estaActualizado();

        int idOrigen = leerEntero("ID del usuario de origen: ");
        int idDestino = leerEntero("ID del usuario de destino: ");

        ConsultaDifusion consulta = consultasService.consultar(idOrigen, idDestino);

        System.out.println();
        System.out.println("--- Resultado ---");
        if (!consulta.alcanzable()) {
            System.out.println("No existe una cadena de difusión de " + consulta.origen() + " a " + consulta.destino() + ".");
        } else {
            System.out.println("Usuarios de la cadena: " + consulta.cadena());
            System.out.println("Tiempo total mínimo:   " + consulta.tiempoTotal() + " min");
        }
        System.out.println(recalcular
                ? "(se corrió Floyd porque la red no estaba preprocesada o cambió)"
                : "(respondido desde las matrices de Floyd ya calculadas)");
    }

    // ------------------------------------------------------------------
    // Cadenas alternativas de difusión (Backtracking)
    // ------------------------------------------------------------------

    private static void mostrarCadenasAlternativas() {
        mostrarUsuariosDisponibles();

        int idOrigen = leerEntero("ID del usuario de origen: ");
        int idDestino = leerEntero("ID del usuario de destino: ");
        int tiempoMax = leerEnteroConDefecto("Tiempo máximo en minutos (Enter = "
                + TIEMPO_MAXIMO_POR_DEFECTO + "): ", TIEMPO_MAXIMO_POR_DEFECTO);
        int maxIntermediarios = leerEnteroConDefecto("Máximo de intermediarios (Enter = "
                + INTERMEDIARIOS_POR_DEFECTO + "): ", INTERMEDIARIOS_POR_DEFECTO);
        List<Integer> excluidos = leerIds("IDs excluidos separados por coma (Enter = ninguno): ");

        ResultadoBacktracking<Usuario> resultado =
                cadenasService.calcular(idOrigen, idDestino, tiempoMax, maxIntermediarios, excluidos);

        System.out.println();
        if (!resultado.hayCadenas()) {
            System.out.println("Ninguna cadena cumple las condiciones.");
            return;
        }

        List<CadenaDifusion<Usuario>> cadenas = resultado.getCadenas();
        System.out.println("--- Cadenas válidas (" + cadenas.size() + ", en el orden en que se encontraron) ---");
        for (int i = 0; i < cadenas.size(); i++) {
            CadenaDifusion<Usuario> c = cadenas.get(i);
            int intermediarios = c.getUsuariosCadena().size() - 2;
            System.out.printf("%2d. %-60s %4d min  (%d %s)%n", i + 1, c.getUsuariosCadena(), c.getTiempoTotal(),
                    intermediarios, intermediarios == 1 ? "intermediario" : "intermediarios");
        }

        CadenaDifusion<Usuario> mejor = resultado.getMejor();
        System.out.println();
        System.out.println("La de menor tiempo total: " + mejor.getUsuariosCadena() + " | " + mejor.getTiempoTotal() + " min");
    }

    // ------------------------------------------------------------------
    // Asignación de moderadores (Branch and Bound)
    // ------------------------------------------------------------------

    private static void mostrarAsignacionModeradores() {
        List<Moderador> moderadores = asignacionService.listarModeradores();
        List<Comunidad> comunidades = asignacionService.listarComunidades();
        Map<Integer, Map<Integer, Integer>> costos = asignacionService.costos();

        System.out.println("--- Costos de asignación (fila: moderador, columna: comunidad) ---");
        System.out.printf("%-16s", "Moderador (lím.)");
        for (Comunidad c : comunidades) {
            System.out.printf("%13s", recortar(c.getNombre(), 12));
        }
        System.out.println();
        for (Moderador m : moderadores) {
            System.out.printf("%-16s", recortar(m.getNombre(), 11) + " (" + m.getLimiteComunidades() + ")");
            for (Comunidad c : comunidades) {
                Integer costo = costos.getOrDefault(m.getId(), Map.of()).get(c.getId());
                String celda = costo == null ? "?"
                        : costo == AsignacionModeradores.INCOMPATIBLE ? "no" : String.valueOf(costo);
                System.out.printf("%13s", celda);
            }
            System.out.println();
        }

        PlanAsignacion plan = asignacionService.asignarModeradores();

        System.out.println();
        System.out.println("--- Asignación de menor costo ---");
        for (Asignacion a : plan.getAsignaciones()) {
            List<String> nombres = new ArrayList<>();
            for (Comunidad c : a.getComunidadesAsignadas()) {
                nombres.add(c.getNombre());
            }
            System.out.printf("%-10s %d/%d  costo %3d  %s%n", a.getModerador().getNombre(),
                    nombres.size(), a.getModerador().getLimiteComunidades(), a.getCosto(),
                    nombres.isEmpty() ? "(sin comunidades)" : String.join(", ", nombres));
        }
        System.out.println();
        System.out.println("Costo total mínimo: " + plan.getCostoTotal());
        System.out.println();
        System.out.println("Criterios de poda del Branch and Bound:");
        System.out.println(" - No se prueba un moderador que ya cubrió su límite de comunidades.");
        System.out.println(" - No se prueba un moderador para una comunidad con la que es incompatible (\"no\").");
        System.out.println(" - Cota inferior = costo acumulado + el menor costo de cada comunidad que falta,");
        System.out.println("   entre los moderadores que todavía tienen cupo.");
        System.out.println(" - Se descarta toda rama cuya cota iguale o supere la mejor solución conocida");
        System.out.println("   (la inicial sale de asignar cada comunidad al más barato con cupo).");
    }


    // ------------------------------------------------------------------
    // Planificación de la gira universitaria (Branch and Bound)
    // ------------------------------------------------------------------

    private static void planificarGira() {
        int presupuesto = leerEnteroConDefecto("Presupuesto máximo (Enter = " + PRESUPUESTO_GIRA_POR_DEFECTO + "): ",
                PRESUPUESTO_GIRA_POR_DEFECTO);
        int tiempoMax = leerEnteroConDefecto("Tiempo máximo en minutos, con traslados y esperas (Enter = "
                + TIEMPO_GIRA_POR_DEFECTO + "): ", TIEMPO_GIRA_POR_DEFECTO);
        LocalTime horaSalida = leerHoraConDefecto("Hora de salida de la sede, HH:mm (Enter = "
                + DatosDemo.HORA_INICIO_GIRA.format(FORMATO_HORA) + "): ", DatosDemo.HORA_INICIO_GIRA);
        LocalDateTime inicioGira = DatosDemo.FECHA_GIRA.atTime(horaSalida);

        ResultadoGira resultado = planificacionService.planificarGira(presupuesto, tiempoMax, inicioGira);

        System.out.println();
        System.out.println("Gira del " + DatosDemo.FECHA_GIRA.format(FORMATO_DIA) + ", salida a las "
                + horaSalida.format(FORMATO_HORA) + " | tiempo máximo: " + tiempoMax + " min | presupuesto: " + presupuesto);
        System.out.println();
        mostrarActividades();
        System.out.println();
        mostrarEquipo();

        System.out.println();
        System.out.println("--- Gira de mayor interés ---");
        if (!resultado.haySolucion()) {
            System.out.println(resultado);
            return;
        }

        List<PasoGira> pasos = planificacionService.detallarRecorrido(resultado, inicioGira);

        System.out.printf("%-2s %-44s %-18s %-12s %7s %7s %7s %6s %7s%n",
                "#", "Institución (localidad)", "Tipo", "Traslado", "Llegada", "Inicio", "Fin", "Espera", "Interés");
        int orden = 1;
        for (PasoGira paso : pasos) {
            Actividad a = paso.actividad();
            String traslado = paso.minutosTraslado() + " min / " + paso.costoTraslado();

            if (paso.esRegreso()) {
                System.out.printf("%-2s %-44s %-18s %-12s %7s%n", "-", "Regreso a la sede", "", traslado,
                        paso.llegada().format(FORMATO_HORA));
            } else {
                System.out.printf("%-2d %-44s %-18s %-12s %7s %7s %7s %6s %7d%n", orden++,
                        recortar(a.getInstitucion() + " (" + a.getLocalidad() + ")", 44), recortar(a.getTipoActividad(), 18),
                        traslado, paso.llegada().format(FORMATO_HORA), paso.inicio().format(FORMATO_HORA),
                        paso.fin().format(FORMATO_HORA), paso.minutosEspera() == 0 ? "-" : paso.minutosEspera() + " min",
                        a.getInteres());
            }
        }
        System.out.println("(traslado = minutos / costo del traslado hasta esa institución)");

        int cargadas = planificacionService.listarActividades().size() - 1;
        int obligatorias = 0;
        for (Actividad a : planificacionService.listarActividades()) {
            if (!a.esSede() && a.esObligatoria()) { obligatorias++; }
        }
        int obligatoriasCumplidas = 0;
        for (Actividad a : resultado.getRecorrido()) {
            if (!a.esSede() && a.esObligatoria()) { obligatoriasCumplidas++; }
        }

        System.out.println();
        System.out.println("Actividades realizadas: " + (pasos.size() - 1) + " de " + cargadas + " cargadas"
                + " (obligatorias cumplidas: " + obligatoriasCumplidas + " de " + obligatorias + ")");
        System.out.println("Tiempo total:           " + resultado.getTiempoTotal() + " min de " + tiempoMax + " disponibles"
                + " (regresa a la sede a las " + pasos.get(pasos.size() - 1).llegada().format(FORMATO_HORA) + ")");
        System.out.println("Costo total:            " + resultado.getCostoTotal() + " de " + presupuesto + " de presupuesto");
        System.out.println("Interés total:          " + resultado.getInteresTotal());
    }

    private static void verDatosGira() {
        mostrarActividades();
        System.out.println();
        mostrarCaminos();
        System.out.println();
        mostrarEquipo();
    }

    // ------------------------------------------------------------------
    // Datos de la gira (altas y bajas, para probar el algoritmo)
    // ------------------------------------------------------------------

    private static void menuDatosGira() {
        int opcion = -1;

        do {
            System.out.println();
            System.out.println("------------ DATOS DE LA GIRA ------------");
            System.out.println(" 1. Agregar actividad");
            System.out.println(" 2. Agregar camino entre dos actividades");
            System.out.println(" 3. Agregar integrante del equipo");
            System.out.println(" 4. Agregar perfil a un integrante");
            System.out.println(" 5. Eliminar actividad");
            System.out.println(" 6. Eliminar camino");
            System.out.println(" 7. Eliminar integrante");
            System.out.println(" 8. Eliminar perfil de un integrante");
            System.out.println(" 0. Volver");
            System.out.println("------------------------------------------");

            opcion = leerEntero("Opción: ");
            System.out.println();

            switch (opcion) {
                case 1 -> agregarActividadGira();
                case 2 -> agregarCaminoGira();
                case 3 -> agregarIntegranteGira();
                case 4 -> agregarPerfilGira();
                case 5 -> eliminarActividadGira();
                case 6 -> eliminarCaminoGira();
                case 7 -> eliminarIntegranteGira();
                case 8 -> eliminarPerfilGira();
                case 0 -> { }
                default -> System.out.println("Opción inválida.");
            }
        } while (opcion != 0);
    }

    private static void agregarActividadGira() {
        String institucion = leerTexto("Institución: ");
        String localidad = leerTexto("Localidad: ");
        String tipo = leerTexto("Tipo de actividad (charla informativa, taller, demostración, feria educativa...): ");
        int duracion = leerEntero("Duración en minutos: ");
        int interes = leerEntero("Puntaje de interés institucional: ");
        int costo = leerEntero("Costo de la actividad: ");
        int integrantes = leerEntero("Integrantes del equipo necesarios: ");

        FranjaHoraria franja = null;
        LocalTime desde = leerHoraConDefecto("Inicio de la franja horaria, HH:mm (Enter = sin restricción de horario): ", null);
        if (desde != null) {
            LocalTime hasta = leerHora("Fin de la franja horaria, HH:mm: ");
            franja = new FranjaHoraria(DatosDemo.FECHA_GIRA.atTime(desde), DatosDemo.FECHA_GIRA.atTime(hasta));
        }
        boolean obligatoria = leerSiNo("¿Es obligatoria? (s/n, Enter = n): ", false);

        FranjaHoraria franjaElegida = franja;
        ejecutar(() -> {
            Actividad a = planificacionService.agregarActividad(institucion, localidad, tipo, duracion, interes, costo,
                    integrantes, franjaElegida, obligatoria);
            System.out.println("Actividad agregada con ID " + a.getId() + " (tipo \"" + a.getTipoActividad() + "\").");
            System.out.println("Conectala con otras actividades usando caminos (opción 2) para que pueda visitarse.");
        });
    }

    private static void agregarCaminoGira() {
        mostrarActividades();
        System.out.println("(ID 0 = la sede; el camino es de ida: para el regreso hay que agregar otro)");

        int idOrigen = leerEntero("ID de la actividad de origen: ");
        int idDestino = leerEntero("ID de la actividad de destino: ");
        int minutos = leerEntero("Tiempo de traslado en minutos: ");
        int costo = leerEntero("Costo del traslado: ");

        ejecutar(() -> {
            Camino c = planificacionService.agregarCamino(idOrigen, idDestino, minutos, costo);
            System.out.println("Camino agregado: " + nombreCorto(c.getOrigen()) + " -> " + nombreCorto(c.getDestino())
                    + " (" + c.getTiempo() + " min, costo " + c.getCosto() + ").");
        });
    }

    private static void agregarIntegranteGira() {
        String nombre = leerTexto("Nombre del integrante: ");

        Integrante[] nuevo = new Integrante[1];
        ejecutar(() -> nuevo[0] = planificacionService.agregarIntegrante(nombre));
        if (nuevo[0] == null) { return; } // No se pudo agregar: ya se mostró el error

        System.out.println("Integrante agregado con ID " + nuevo[0].getId() + ".");
        while (true) {
            String perfil = leerTextoOpcional("Perfil de " + nuevo[0].getNombre()
                    + " (tipo de actividad que puede realizar, Enter para terminar): ");
            if (perfil.isEmpty()) { return; }

            ejecutar(() -> System.out.println("Perfil agregado: " + planificacionService.agregarPerfil(nuevo[0].getId(), perfil)));
        }
    }

    private static void agregarPerfilGira() {
        mostrarEquipo();

        int idIntegrante = leerEntero("ID del integrante: ");
        String perfil = leerTexto("Perfil (tipo de actividad): ");

        ejecutar(() -> System.out.println("Perfil agregado: " + planificacionService.agregarPerfil(idIntegrante, perfil)));
    }

    private static void eliminarActividadGira() {
        mostrarActividades();

        int id = leerEntero("ID de la actividad a eliminar: ");

        ejecutar(() -> {
            planificacionService.eliminarActividad(id);
            System.out.println("Actividad eliminada junto con todos sus caminos.");
        });
    }

    private static void eliminarCaminoGira() {
        mostrarCaminos();

        int idOrigen = leerEntero("ID de la actividad de origen: ");
        int idDestino = leerEntero("ID de la actividad de destino: ");

        ejecutar(() -> {
            planificacionService.eliminarCamino(idOrigen, idDestino);
            System.out.println("Camino eliminado.");
        });
    }

    private static void eliminarIntegranteGira() {
        mostrarEquipo();

        int id = leerEntero("ID del integrante a eliminar: ");

        ejecutar(() -> {
            planificacionService.eliminarIntegrante(id);
            System.out.println("Integrante eliminado.");
        });
    }

    private static void eliminarPerfilGira() {
        mostrarEquipo();

        int idIntegrante = leerEntero("ID del integrante: ");
        String perfil = leerTexto("Perfil a quitar: ");

        ejecutar(() -> {
            planificacionService.eliminarPerfil(idIntegrante, perfil);
            System.out.println("Perfil eliminado.");
        });
    }

    /**
     * Ejecuta una alta o baja de la gira. Si falla por un dato inválido o por un id que no existe, muestra el error y
     * sigue: así se puede volver a intentar sin salir del submenú. Solo envuelve llamadas a los services, no lecturas
     * de la consola (cuando se cierra la entrada estándar, el NoSuchElementException tiene que llegar hasta main).
     */
    private static void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | NoSuchElementException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Presentación de los datos de la gira
    // ------------------------------------------------------------------

    private static void mostrarActividades() {
        System.out.println("--- ACTIVIDADES (ID 0 = sede de la universidad, donde empieza y termina la gira) ---");
        System.out.printf("%-3s %-36s %-18s %-19s %5s %7s %6s %7s  %-13s %s%n",
                "ID", "Institución", "Localidad", "Tipo", "Dur.", "Interés", "Costo", "Equipo", "Franja", "Oblig.");
        int cantidad = 0;
        for (Actividad a : planificacionService.listarActividades()) {
            if (a.esSede()) { continue; }
            cantidad++;
            System.out.printf("%-3d %-36s %-18s %-19s %5d %7d %6d %7d  %-13s %s%n", a.getId(),
                    recortar(a.getInstitucion(), 36), recortar(a.getLocalidad(), 18), recortar(a.getTipoActividad(), 19),
                    a.getDuracion(), a.getInteres(), a.getCosto(), a.getIntegrantesNecesarios(),
                    formatearFranja(a.getFranjaHoraria()), a.esObligatoria() ? "sí" : "no");
        }
        if (cantidad == 0) {
            System.out.println("(todavía no hay actividades)");
        }
        System.out.println("(Dur. en minutos; Equipo = integrantes necesarios con el perfil del tipo de actividad)");
    }

    private static void mostrarCaminos() {
        System.out.println("--- CAMINOS (sentido del traslado, tiempo y costo) ---");
        List<Camino> caminos = planificacionService.listarCaminos();
        for (Camino c : caminos) {
            System.out.printf("%-3d %-30s -> %-3d %-30s %5d min %6d%n", c.getOrigen().getId(),
                    recortar(nombreCorto(c.getOrigen()), 30), c.getDestino().getId(),
                    recortar(nombreCorto(c.getDestino()), 30), c.getTiempo(), c.getCosto());
        }
        if (caminos.isEmpty()) {
            System.out.println("(todavía no hay caminos)");
        }
    }

    private static void mostrarEquipo() {
        System.out.println("--- EQUIPO UNIVERSITARIO ---");
        List<Integrante> integrantes = planificacionService.listarIntegrantes();
        for (Integrante i : integrantes) {
            System.out.printf("%-3d %-14s %s%n", i.getId(), recortar(i.getNombre(), 14),
                    i.getPerfiles().isEmpty() ? "(sin perfiles)" : String.join(", ", i.getPerfiles()));
        }
        if (integrantes.isEmpty()) {
            System.out.println("(todavía no hay integrantes)");
        }
    }

    private static String nombreCorto(Actividad actividad) {
        return actividad.esSede() ? "Sede" : actividad.getInstitucion();
    }

    private static String formatearFranja(FranjaHoraria franja) {
        if (franja == null) {
            return "sin franja";
        }
        LocalDate dia = DatosDemo.FECHA_GIRA;
        if (franja.getHoraInicio().toLocalDate().equals(dia) && franja.getHoraFin().toLocalDate().equals(dia)) {
            return franja.getHoraInicio().format(FORMATO_HORA) + "-" + franja.getHoraFin().format(FORMATO_HORA);
        }
        return franja.getHoraInicio().format(FORMATO_FECHA) + " a " + franja.getHoraFin().format(FORMATO_FECHA);
    }

    // ------------------------------------------------------------------
    // Auxiliares de presentación
    // ------------------------------------------------------------------

    private static void mostrarUsuariosDisponibles() {
        System.out.println("Usuarios disponibles:");
        for (Usuario u : redService.listarUsuarios()) {
            System.out.println("  " + u);
        }
    }

    private static String recortar(String texto, int largo) {
        return texto.length() <= largo ? texto : texto.substring(0, largo - 1) + "…";
    }

    // ------------------------------------------------------------------
    // Lectura de consola
    // ------------------------------------------------------------------

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Ingresá un número entero válido.");
            }
        }
    }

    private static List<Integer> leerIds(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            List<Integer> ids = new ArrayList<>();
            if (linea.isEmpty()) {
                return ids;
            }
            try {
                for (String parte : linea.split(",")) {
                    ids.add(Integer.parseInt(parte.trim()));
                }
                return ids;
            } catch (NumberFormatException e) {
                System.out.println("Ingresá ids enteros separados por coma (por ejemplo: 3, 5).");
            }
        }
    }

    private static int leerEnteroConDefecto(String mensaje, int valorPorDefecto) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            if (linea.isEmpty()) {
                return valorPorDefecto;
            }
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Ingresá un número entero válido.");
            }
        }
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            String texto = leerTextoOpcional(mensaje);
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("No puede estar vacío.");
        }
    }

    private static String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private static boolean leerSiNo(String mensaje, boolean valorPorDefecto) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim().toLowerCase();
            if (linea.isEmpty()) {
                return valorPorDefecto;
            }
            if (linea.equals("s") || linea.equals("si") || linea.equals("sí")) {
                return true;
            }
            if (linea.equals("n") || linea.equals("no")) {
                return false;
            }
            System.out.println("Respondé s o n.");
        }
    }

    private static LocalTime leerHora(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                return LocalTime.parse(linea, FORMATO_HORA_LECTURA);
            } catch (DateTimeParseException e) {
                System.out.println("Ingresá una hora válida con formato HH:mm (por ejemplo: 09:30).");
            }
        }
    }

    private static LocalTime leerHoraConDefecto(String mensaje, LocalTime valorPorDefecto) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            if (linea.isEmpty()) {
                return valorPorDefecto;
            }
            try {
                return LocalTime.parse(linea, FORMATO_HORA_LECTURA);
            } catch (DateTimeParseException e) {
                System.out.println("Ingresá una hora válida con formato HH:mm (por ejemplo: 09:30).");
            }
        }
    }
}