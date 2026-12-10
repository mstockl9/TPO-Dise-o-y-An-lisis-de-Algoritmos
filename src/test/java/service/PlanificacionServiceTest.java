
package service;

import algoritmos.resultado.ResultadoGira;
import datos.DatosDemo;
import datos.Plataforma;
import model.Actividad;
import model.FranjaHoraria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class PlanificacionServiceTest {

    private static final LocalDateTime INICIO = DatosDemo.FECHA_GIRA.atTime(DatosDemo.HORA_INICIO_GIRA);

    private Plataforma plataforma;
    private PlanificacionService service;

    @BeforeEach
    void setUp() {
        plataforma = new Plataforma();
        new DatosDemo().cargarEn(plataforma);
        service = new PlanificacionService(plataforma);
    }

    private static List<Integer> ids(ResultadoGira resultado) {
        return resultado.getRecorrido().stream().map(Actividad::getId).toList();
    }

    @Test
    void mejoraLaSolucionGreedyInicial() {
        // El Greedy llega a 155; el óptimo es 165
        ResultadoGira resultado = service.planificarGira(250, 480, INICIO);

        assertTrue(resultado.haySolucion());
        assertEquals(List.of(0, 1, 2, 7, 5, 0), ids(resultado));
        assertEquals(165, resultado.getInteresTotal());
        assertEquals(455, resultado.getTiempoTotal());
        assertEquals(202, resultado.getCostoTotal());
    }

    @Test
    void conMenosPresupuestoElOptimoCambia() {
        // El Greedy llega a 115; el óptimo es 135
        ResultadoGira resultado = service.planificarGira(200, 480, INICIO);

        assertEquals(List.of(0, 1, 2, 7, 0), ids(resultado));
        assertEquals(135, resultado.getInteresTotal());
        assertEquals(385, resultado.getTiempoTotal());
        assertEquals(170, resultado.getCostoTotal());
    }

    @Test
    void conMenosTiempoElOptimoCambia() {
        // El Greedy llega a 100; el óptimo es 115
        ResultadoGira resultado = service.planificarGira(250, 360, INICIO);

        assertEquals(List.of(0, 3, 2, 0), ids(resultado));
        assertEquals(115, resultado.getInteresTotal());
    }

    @Test
    void siLaObligatoriaNoEntraNoHayGira() {
        // La #2 termina a las 11:30 como muy pronto y volver lleva 65 minutos más
        assertFalse(service.planificarGira(250, 240, INICIO).haySolucion());
        assertFalse(service.planificarGira(250, 120, INICIO).haySolucion());
    }

    @Test
    void siElPresupuestoNoAlcanzaParaLaObligatoriaNoHayGira() {
        assertFalse(service.planificarGira(50, 480, INICIO).haySolucion());
    }

    @Test
    void todasLasGirasCumplenLasCondiciones() {
        int[] presupuestos = {100, 150, 200, 250, 400, 1000};
        int[] tiempos = {300, 360, 420, 480, 600};

        for (int presupuesto : presupuestos) {
            for (int tiempo : tiempos) {
                ResultadoGira resultado = service.planificarGira(presupuesto, tiempo, INICIO);
                if (!resultado.haySolucion()) { continue; }

                List<Integer> recorrido = ids(resultado);
                String caso = "presupuesto " + presupuesto + ", tiempo " + tiempo;

                assertEquals(0, recorrido.get(0), caso);
                assertEquals(0, recorrido.get(recorrido.size() - 1), caso);
                assertTrue(recorrido.contains(2), "falta la obligatoria. " + caso);
                assertFalse(recorrido.contains(6), "la #6 no se puede realizar. " + caso);

                List<Integer> visitadas = recorrido.subList(1, recorrido.size() - 1);
                assertEquals(visitadas.size(), new HashSet<>(visitadas).size(), "visita repetida. " + caso);

                assertTrue(resultado.getTiempoTotal() <= tiempo, caso);
                assertTrue(resultado.getCostoTotal() <= presupuesto, caso);
            }
        }
    }

    @Test
    void conMasRecursosElInteresNuncaBaja() {
        int anterior = -1;
        for (int tiempo : new int[]{300, 360, 420, 480, 600}) {
            ResultadoGira resultado = service.planificarGira(1000, tiempo, INICIO);
            int interes = resultado.haySolucion() ? resultado.getInteresTotal() : -1;

            assertTrue(interes >= anterior, "con " + tiempo + " minutos bajó de " + anterior + " a " + interes);
            anterior = interes;
        }
    }

    @Test
    void sinPerfilesLaGiraNoEsPosible() {
        // Solo Martín y Julia hacen talleres: sin ellos la obligatoria #2 es imposible
        plataforma.eliminarIntegrante(2);
        plataforma.eliminarIntegrante(3);

        assertFalse(service.planificarGira(1000, 1000, INICIO).haySolucion());
    }

    @Test
    void sinLaObligatoriaElEquipoSigueGenerandoGiras() {
        plataforma.eliminarActividad(2);

        ResultadoGira resultado = service.planificarGira(1000, 1000, INICIO);

        assertTrue(resultado.haySolucion());
        assertFalse(ids(resultado).contains(2));
        assertFalse(ids(resultado).contains(6)); // Sigue sin poder realizarse
    }

    @Test
    void rechazaCriteriosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> service.planificarGira(0, 480, INICIO));
        assertThrows(IllegalArgumentException.class, () -> service.planificarGira(250, 0, INICIO));
        assertThrows(IllegalArgumentException.class, () -> service.planificarGira(250, 480, null));
    }

    @Test
    void noPlanificaSinActividadesNiIntegrantes() {
        Plataforma vacia = new Plataforma();
        PlanificacionService servicioVacio = new PlanificacionService(vacia);

        assertThrows(IllegalArgumentException.class, () -> servicioVacio.planificarGira(250, 480, INICIO));

        servicioVacio.agregarActividad("Escuela", "Pinamar", "taller", 60, 30, 10, 1, null, false);

        assertThrows(IllegalArgumentException.class, () -> servicioVacio.planificarGira(250, 480, INICIO));
    }

    // ------------------------------------------------------------------
    // Detalle del recorrido
    // ------------------------------------------------------------------

    @Test
    void elDetalleCoincideConLosTotalesDelResultado() {
        ResultadoGira resultado = service.planificarGira(250, 480, INICIO);

        List<PasoGira> pasos = service.detallarRecorrido(resultado, INICIO);

        assertEquals(5, pasos.size());
        assertEquals(List.of(1, 2, 7, 5, 0), pasos.stream().map(p -> p.actividad().getId()).toList());
        assertEquals(DatosDemo.FECHA_GIRA.atTime(8, 40), pasos.get(0).llegada());
        assertEquals(DatosDemo.FECHA_GIRA.atTime(10, 10), pasos.get(1).inicio());
        assertEquals(DatosDemo.FECHA_GIRA.atTime(11, 40), pasos.get(1).fin());

        PasoGira regreso = pasos.get(pasos.size() - 1);
        assertTrue(regreso.esRegreso());
        assertNull(regreso.inicio());
        assertEquals(INICIO.plusMinutes(resultado.getTiempoTotal()), regreso.llegada());
        assertEquals(resultado.getCostoTotal(), regreso.costoAcumulado());
    }

    @Test
    void esperaAQueAbraLaFranjaSiLlegaAntes() {
        Plataforma chica = new Plataforma();
        PlanificacionService s = new PlanificacionService(chica);
        s.agregarActividad("Escuela A", "Pinamar", "taller", 60, 30, 10, 1,
                new FranjaHoraria(DatosDemo.FECHA_GIRA.atTime(9, 0), DatosDemo.FECHA_GIRA.atTime(10, 0)), false);
        s.agregarCamino(0, 1, 20, 5);
        s.agregarCamino(1, 0, 20, 5);
        s.agregarPerfil(s.agregarIntegrante("Ana").getId(), "taller");

        ResultadoGira resultado = s.planificarGira(100, 300, INICIO);
        List<PasoGira> pasos = s.detallarRecorrido(resultado, INICIO);

        assertEquals(DatosDemo.FECHA_GIRA.atTime(8, 20), pasos.get(0).llegada());
        assertEquals(DatosDemo.FECHA_GIRA.atTime(9, 0), pasos.get(0).inicio());
        assertEquals(40, pasos.get(0).minutosEspera());
        assertEquals(140, resultado.getTiempoTotal()); // 20 de ida + 40 de espera + 60 de actividad + 20 de vuelta
    }

    @Test
    void noSePuedeDetallarUnaGiraSinSolucion() {
        ResultadoGira sinSolucion = service.planificarGira(250, 120, INICIO);

        assertThrows(IllegalArgumentException.class, () -> service.detallarRecorrido(sinSolucion, INICIO));
        assertThrows(IllegalArgumentException.class, () -> service.detallarRecorrido(null, INICIO));
    }

    // ------------------------------------------------------------------
    // Altas y bajas
    // ------------------------------------------------------------------

    @Test
    void listaLaSedeLasActividadesLosCaminosYElEquipo() {
        assertEquals(8, service.listarActividades().size());
        assertTrue(service.listarActividades().get(0).esSede());
        assertEquals(43, service.listarCaminos().size());
        assertEquals(3, service.listarIntegrantes().size());
    }

    @Test
    void validaLosDatosDeUnaActividadNueva() {
        FranjaHoraria alReves = new FranjaHoraria(DatosDemo.FECHA_GIRA.atTime(11, 0), DatosDemo.FECHA_GIRA.atTime(10, 0));
        FranjaHoraria corta = new FranjaHoraria(DatosDemo.FECHA_GIRA.atTime(10, 0), DatosDemo.FECHA_GIRA.atTime(10, 30));

        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad(" ", "Pinamar", "taller", 60, 30, 10, 1, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "", "taller", 60, 30, 10, 1, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "Pinamar", " ", 60, 30, 10, 1, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "Pinamar", "taller", 0, 30, 10, 1, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "Pinamar", "taller", 60, 30, 10, 0, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "Pinamar", "taller", 60, 30, 10, 1, alReves, false));
        assertThrows(IllegalArgumentException.class, () -> service.agregarActividad("Escuela", "Pinamar", "taller", 60, 30, 10, 1, corta, false));
        assertEquals(8, service.listarActividades().size()); // No se agregó ninguna
    }

    @Test
    void laNuevaActividadRecibeElSiguienteId() {
        Actividad nueva = service.agregarActividad("Escuela Nueva", "Pinamar", "Taller", 60, 30, 10, 1, null, false);

        assertEquals(8, nueva.getId());
        assertEquals("taller", nueva.getTipoActividad());
    }

    @Test
    void unaActividadNuevaSeIncorporaAlRecorrido() {
        // Con un perfil que la cubra (Martín hace demostraciones) y caminos desde la obligatoria y hacia la sede
        Actividad nueva = service.agregarActividad("Escuela Nueva", "Pinamar", "demostración", 30, 500, 10, 1, null, false);
        service.agregarCamino(2, nueva.getId(), 10, 5);
        service.agregarCamino(nueva.getId(), 0, 10, 5);

        ResultadoGira resultado = service.planificarGira(1000, 1000, INICIO);

        assertTrue(ids(resultado).contains(nueva.getId()));
        assertTrue(resultado.getInteresTotal() >= 500);
    }

    @Test
    void laSedeSoloEsElInicioYElFinDeLaGira() {
        // La nueva actividad solo se conecta con la sede: pasar por ella obligaría a terminar la gira sin hacer la #2
        Actividad nueva = service.agregarActividad("Escuela Nueva", "Pinamar", "demostración", 30, 500, 10, 1, null, false);
        service.agregarCamino(0, nueva.getId(), 10, 5);
        service.agregarCamino(nueva.getId(), 0, 10, 5);

        ResultadoGira resultado = service.planificarGira(1000, 1000, INICIO);

        assertFalse(ids(resultado).contains(nueva.getId()));
    }

    @Test
    void eliminarUnaActividadEliminaSusCaminos() {
        service.eliminarActividad(7);

        assertEquals(7, service.listarActividades().size());
        assertTrue(service.listarCaminos().stream()
                .noneMatch(c -> c.getOrigen().getId() == 7 || c.getDestino().getId() == 7));
        assertEquals(43 - 6 - 6, service.listarCaminos().size()); // la #7 tenía 6 caminos de salida y 6 de entrada
    }

    @Test
    void noSePuedeEliminarLaSede() {
        assertThrows(IllegalArgumentException.class, () -> service.eliminarActividad(0));
        assertThrows(NoSuchElementException.class, () -> service.eliminarActividad(99));
    }

    @Test
    void validaLosCaminos() {
        assertThrows(NoSuchElementException.class, () -> service.agregarCamino(0, 99, 10, 5));
        assertThrows(IllegalArgumentException.class, () -> service.agregarCamino(0, 1, 10, 5));  // Ya existe
        assertThrows(IllegalArgumentException.class, () -> service.agregarCamino(3, 3, 10, 5));  // Consigo mismo
        assertThrows(IllegalArgumentException.class, () -> service.agregarCamino(1, 6, 0, 5));   // Sin tiempo
        assertThrows(NoSuchElementException.class, () -> service.eliminarCamino(1, 6));          // No existe

        service.eliminarCamino(0, 1);
        assertEquals(42, service.listarCaminos().size());
    }

    @Test
    void losPerfilesSeComparanSinImportarMayusculasNiEspacios() {
        Plataforma chica = new Plataforma();
        PlanificacionService s = new PlanificacionService(chica);
        s.agregarActividad("Escuela A", "Pinamar", "Taller", 60, 30, 10, 1, null, false);
        s.agregarCamino(0, 1, 20, 5);
        s.agregarCamino(1, 0, 20, 5);
        int ana = s.agregarIntegrante("Ana").getId();

        assertEquals("taller", s.agregarPerfil(ana, " TALLER "));
        assertThrows(IllegalArgumentException.class, () -> s.agregarPerfil(ana, "taller")); // Ya lo tiene

        assertTrue(s.planificarGira(100, 300, INICIO).haySolucion());

        s.eliminarPerfil(ana, "Taller");
        assertFalse(s.planificarGira(100, 300, INICIO).haySolucion());
    }

    @Test
    void validaIntegrantesYPerfiles() {
        assertThrows(IllegalArgumentException.class, () -> service.agregarIntegrante("  "));
        assertThrows(IllegalArgumentException.class, () -> service.agregarPerfil(99, "taller"));
        assertThrows(IllegalArgumentException.class, () -> service.agregarPerfil(1, " "));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarPerfil(1, "taller")); // Laura no lo tiene
        assertThrows(IllegalArgumentException.class, () -> service.eliminarIntegrante(99));

        service.eliminarIntegrante(1);
        assertEquals(2, service.listarIntegrantes().size());
    }
}