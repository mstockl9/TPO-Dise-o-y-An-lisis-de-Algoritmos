package datos;

import model.FranjaHoraria;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Escenario de demo. Reemplaza todo lo que tenga la plataforma.
 *
 * Red (8 usuarios, 14 vínculos dirigidos):
 *  - Ana -> Bruno directo tarda 10 min, pero Ana -> Carla -> Bruno tarda 7.
 *  - Bruno <-> Diego y Carla <-> Eva son vínculos de ida y vuelta.
 *  - La cadena más rápida de Ana a Gina es Ana -> Carla -> Eva -> Franco -> Gina (17 min).
 *  - Hugo solo tiene un vínculo de salida: nadie le transmite, es inalcanzable desde el resto.
 *
 * Muro (12 publicaciones):
 *  - Mismo momento: #2 y #3, #4 y #9, #7 y #12 (desempata el id menor).
 *  - Misma relevancia: #2, #3 y #5 (8); #1 y #8 (16); #4 y #9 (35) (desempata la más reciente
 *    y, si también coinciden en fecha, el id menor).
 *
 * Iniciativas (8): con presupuesto 50, elegir por impacto/costo (Greedy) toma #1 (6 por unidad),
 * #2 (5) y #5 (2,67): costo 45, impacto 200. La mochila elige #2 y #3: costo 50, impacto 220.
 *
 * Moderación (4 candidatos, 5 comunidades): asignar cada comunidad al más barato con cupo libre
 * (la cota inicial del Branch and Bound) gasta el cupo de Lucía en Programación y Matemática y
 * cuesta 34. El óptimo, único, cuesta 31: Lucía -> Programación y Diseño, Sofía -> Matemática,
 * Mateo -> Física, Tomás -> Economía.
 *
 * Gira universitaria (sede + 7 actividades, 43 caminos dirigidos, 3 integrantes): el 20/10/2026, saliendo a las 08:00.
 *  - Equipo: Laura (charla informativa, feria educativa), Martín (taller, demostración) y Julia (charla informativa, taller).
 *  - La #2 (Colegio San Martín) es obligatoria, necesita 2 integrantes y solo se puede hacer de 10:00 a 13:00: si el equipo
 *    llega antes, espera. La #6 (Colegio Nacional) pide 2 integrantes con perfil de feria educativa y solo Laura lo tiene:
 *    nunca puede realizarse. Los traslados de ida y de vuelta no tardan lo mismo y no hay un camino entre todos los pares
 *    (a la #6, por ejemplo, solo se llega desde la sede).
 *  - Con presupuesto 250 y 480 minutos (los valores por defecto del menú): el Greedy inicial arma una gira de interés 155,
 *    y el Branch and Bound encuentra la óptima: Sede -> #1 -> #2 -> #7 -> #5 -> Sede (interés 165, 455 min, costo 202).
 *  - Con presupuesto 200 y 480 minutos: el Greedy llega a 115 y el óptimo es Sede -> #1 -> #2 -> #7 -> Sede (interés 135).
 *  - Con presupuesto 250 y 360 minutos: óptimo Sede -> #3 -> #2 -> Sede (interés 115); el Greedy llega a 100.
 *  - Con 240 minutos o menos no existe gira posible: la obligatoria #2 no termina antes de las 11:30 y volver lleva 65 más.
 */
public class DatosDemo {

    /** Día de la gira de demo; las franjas horarias de las actividades están en este día. */
    public static final LocalDate FECHA_GIRA = LocalDate.of(2026, 10, 20);

    /** Hora a la que sale de la sede la gira de demo. */
    public static final LocalTime HORA_INICIO_GIRA = LocalTime.of(8, 0);

    public void cargarEn(Plataforma plataforma) {
        // Un solo bloqueo para todo: ningún pedido ve la demo a medio cargar
        synchronized (plataforma) {
            plataforma.vaciar();
            cargarRed(plataforma);
            cargarPublicaciones(plataforma);
            cargarIniciativas(plataforma);
            cargarModeracion(plataforma);
            cargarGira(plataforma);
        }
    }

    private void cargarGira(Plataforma plataforma) {
        plataforma.agregarActividad("Escuela de Educación Técnica N°1", "Pinamar", "charla informativa", 60, 40, 30, 1, null, false);
        plataforma.agregarActividad("Colegio San Martín", "Villa Gesell", "taller", 90, 60, 50, 2, franja(10, 0, 13, 0), true);
        plataforma.agregarActividad("Instituto Superior del Mar", "Mar de las Pampas", "demostración", 75, 55, 60, 1, null, false);
        plataforma.agregarActividad("Escuela Agraria", "General Madariaga", "feria educativa", 120, 90, 80, 1, franja(9, 0, 15, 0), false);
        plataforma.agregarActividad("Liceo Municipal", "Ostende", "charla informativa", 45, 30, 20, 1, franja(13, 0, 16, 30), false);
        plataforma.agregarActividad("Colegio Nacional", "Dolores", "feria educativa", 150, 120, 100, 2, null, false);
        plataforma.agregarActividad("Escuela de Arte", "Valeria del Mar", "taller", 60, 35, 25, 1, null, false);

        // Traslados (el 0 es la sede): origen, destino, minutos, costo. No hay un camino entre todos los pares.
        int[][] caminos = {
                {0, 1, 40, 15}, {0, 2, 60, 25}, {0, 3, 75, 30}, {0, 4, 90, 35}, {0, 5, 50, 20}, {0, 6, 120, 50},
                {0, 7, 55, 20}, {1, 0, 45, 15}, {1, 2, 30, 12}, {1, 3, 50, 20}, {1, 4, 70, 28}, {1, 5, 25, 10},
                {1, 7, 20, 8}, {2, 0, 65, 25}, {2, 1, 35, 12}, {2, 3, 25, 10}, {2, 4, 60, 24}, {2, 5, 40, 16},
                {2, 7, 45, 18}, {3, 0, 70, 30}, {3, 1, 55, 22}, {3, 2, 30, 10}, {3, 4, 35, 14}, {3, 7, 50, 20},
                {4, 0, 85, 35}, {4, 1, 75, 30}, {4, 2, 65, 26}, {4, 3, 40, 14}, {4, 5, 55, 22}, {4, 7, 60, 24},
                {5, 0, 50, 20}, {5, 1, 25, 10}, {5, 2, 45, 16}, {5, 4, 50, 22}, {5, 7, 30, 12}, {6, 0, 115, 50},
                {6, 4, 60, 24}, {7, 0, 60, 20}, {7, 1, 20, 8}, {7, 2, 50, 18}, {7, 3, 55, 22}, {7, 4, 65, 26}, {7, 5, 35, 12},
        };
        for (int[] c : caminos) {
            plataforma.agregarCamino(c[0], c[1], c[2], c[3]);
        }

        int laura = plataforma.agregarIntegrante("Laura").getId();
        int martin = plataforma.agregarIntegrante("Martín").getId();
        int julia = plataforma.agregarIntegrante("Julia").getId();

        plataforma.agregarPerfil(laura, "charla informativa");
        plataforma.agregarPerfil(laura, "feria educativa");
        plataforma.agregarPerfil(martin, "taller");
        plataforma.agregarPerfil(martin, "demostración");
        plataforma.agregarPerfil(julia, "charla informativa");
        plataforma.agregarPerfil(julia, "taller");
    }

    private FranjaHoraria franja(int horaInicio, int minutoInicio, int horaFin, int minutoFin) {
        return new FranjaHoraria(FECHA_GIRA.atTime(horaInicio, minutoInicio), FECHA_GIRA.atTime(horaFin, minutoFin));
    }

    private void cargarModeracion(Plataforma plataforma) {
        plataforma.agregarComunidad("Programación");  // 1
        plataforma.agregarComunidad("Matemática");    // 2
        plataforma.agregarComunidad("Diseño");        // 3
        plataforma.agregarComunidad("Física");        // 4
        plataforma.agregarComunidad("Economía");      // 5

        plataforma.agregarModerador("Lucía", 2);      // 1
        plataforma.agregarModerador("Mateo", 2);      // 2
        plataforma.agregarModerador("Sofía", 1);      // 3
        plataforma.agregarModerador("Tomás", 2);      // 4

        // Costo de cada moderador (fila) para cada comunidad (columna)
        int[][] costos = {
                //  Prog Mat Dis Fís Eco
                {    4,  5,  6, 14, 12 },   // Lucía
                {    6,  9, 15,  7, 10 },   // Mateo
                {   10,  6, 12, 11,  9 },   // Sofía
                {   12, 11, 10, 13,  8 },   // Tomás
        };
        for (int m = 0; m < costos.length; m++) {
            for (int c = 0; c < costos[m].length; c++) {
                plataforma.definirCosto(m + 1, c + 1, costos[m][c]);
            }
        }
    }

    private void cargarRed(Plataforma plataforma) {
        plataforma.agregarUsuario("Ana");      // 1
        plataforma.agregarUsuario("Bruno");    // 2
        plataforma.agregarUsuario("Carla");    // 3
        plataforma.agregarUsuario("Diego");    // 4
        plataforma.agregarUsuario("Eva");      // 5
        plataforma.agregarUsuario("Franco");   // 6
        plataforma.agregarUsuario("Gina");     // 7
        plataforma.agregarUsuario("Hugo");     // 8

        plataforma.agregarVinculo(1, 2, 10);   // directo Ana -> Bruno...
        plataforma.agregarVinculo(1, 3, 3);
        plataforma.agregarVinculo(3, 2, 4);    // ...pierde contra Ana -> Carla -> Bruno (7)
        plataforma.agregarVinculo(2, 4, 5);
        plataforma.agregarVinculo(4, 2, 6);    // Bruno <-> Diego
        plataforma.agregarVinculo(3, 4, 12);
        plataforma.agregarVinculo(3, 5, 8);
        plataforma.agregarVinculo(5, 3, 5);    // Carla <-> Eva
        plataforma.agregarVinculo(5, 6, 2);
        plataforma.agregarVinculo(4, 6, 7);
        plataforma.agregarVinculo(6, 7, 4);
        plataforma.agregarVinculo(2, 7, 15);
        plataforma.agregarVinculo(7, 1, 9);
        plataforma.agregarVinculo(8, 4, 3);    // Hugo transmite a Diego, pero nadie le transmite a Hugo
    }

    private void cargarPublicaciones(Plataforma plataforma) {
        plataforma.agregarPublicacion("Ana",    LocalDateTime.of(2026, 10, 10, 9, 0),   10, 2);  // #1  relevancia 16
        plataforma.agregarPublicacion("Bruno",  LocalDateTime.of(2026, 10, 12, 18, 30), 5, 1);   // #2  relevancia 8
        plataforma.agregarPublicacion("Carla",  LocalDateTime.of(2026, 10, 12, 18, 30), 8, 0);   // #3  relevancia 8, misma fecha que #2
        plataforma.agregarPublicacion("Diego",  LocalDateTime.of(2026, 10, 14, 12, 0),  20, 5);  // #4  relevancia 35
        plataforma.agregarPublicacion("Eva",    LocalDateTime.of(2026, 10, 15, 8, 15),  2, 2);   // #5  relevancia 8, más reciente que #2 y #3
        plataforma.agregarPublicacion("Franco", LocalDateTime.of(2026, 10, 8, 20, 0),   30, 4);  // #6  relevancia 42
        plataforma.agregarPublicacion("Gina",   LocalDateTime.of(2026, 10, 16, 10, 0),  1, 0);   // #7  relevancia 1
        plataforma.agregarPublicacion("Hugo",   LocalDateTime.of(2026, 10, 11, 15, 45), 4, 4);   // #8  relevancia 16, más reciente que #1
        plataforma.agregarPublicacion("Ana",    LocalDateTime.of(2026, 10, 14, 12, 0),  11, 8);  // #9  relevancia 35, misma fecha que #4
        plataforma.agregarPublicacion("Bruno",  LocalDateTime.of(2026, 10, 15, 21, 0),  0, 0);   // #10 relevancia 0
        plataforma.agregarPublicacion("Carla",  LocalDateTime.of(2026, 10, 13, 17, 10), 14, 1);  // #11 relevancia 17
        plataforma.agregarPublicacion("Eva",    LocalDateTime.of(2026, 10, 16, 10, 0),  6, 2);   // #12 relevancia 12, misma fecha que #7
    }

    private void cargarIniciativas(Plataforma plataforma) {
        // Presupuesto 50: Greedy por impacto/costo -> #1, #2, #5 (impacto 200); mochila -> #2, #3 (impacto 220)
        plataforma.agregarIniciativa(10, 60);    // #1 impacto/costo 6
        plataforma.agregarIniciativa(20, 100);   // #2 5
        plataforma.agregarIniciativa(30, 120);   // #3 4
        plataforma.agregarIniciativa(25, 55);    // #4 2,2
        plataforma.agregarIniciativa(15, 40);    // #5 2,67
        plataforma.agregarIniciativa(80, 200);   // #6 2,5
        plataforma.agregarIniciativa(40, 90);    // #7 2,25
        plataforma.agregarIniciativa(35, 70);    // #8 2
    }
}