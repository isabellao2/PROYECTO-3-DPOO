import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.Reserva;
import Excepciones.ClubException;
import Usuarios.Socio;

/**
 * Pruebas adicionales del paquete DeporteIndividual: validaciones de constructores,
 * getters, bloqueos de instalaciones, estadísticas y casos límite.
 */
class DeporteIndividualCoberturaTest {

    private Instalacion cancha;
    private Instalacion mesa;
    private DisciplinaIndividual tenis;
    private Socio ana;
    private Socio bruno;
    private Socio carla;

    @BeforeEach
    void preparar() {
        cancha = new Instalacion("Cancha Tenis 1", "Cancha de tenis", 4, false);
        mesa = new Instalacion("Mesa 1", "Mesa de tenis de mesa", 2, true);
        tenis = new DisciplinaIndividual("Tenis", 1);
        tenis.agregarInstalacion(cancha);

        ana = new Socio("ana", "1234", 20);
        bruno = new Socio("bruno", "1234", 21);
        carla = new Socio("carla", "1234", 22);
        ana.inscribirseEnDisciplina(tenis, "Principiante");
        bruno.inscribirseEnDisciplina(tenis, "Principiante");
        carla.inscribirseEnDisciplina(tenis, "Avanzado");
    }

    private LocalDateTime hora(int hora, int minuto) {
        return LocalDateTime.of(2026, 11, 20, hora, minuto);
    }

    // ---------- Instalacion ----------

    @Test
    void instalacionRechazaDatosInvalidos() {
        assertThrows(ClubException.class, () -> new Instalacion(" ", "Cancha de tenis", 4, false));
        assertThrows(ClubException.class, () -> new Instalacion("C", " ", 4, false));
        assertThrows(ClubException.class, () -> new Instalacion("C", "Cancha de tenis", 0, false));
    }

    @Test
    void instalacionExponeSusDatos() {
        assertEquals("Cancha Tenis 1", cancha.getNombre());
        assertEquals("Cancha de tenis", cancha.getTipo());
        assertEquals(4, cancha.getCapacidad());
        assertFalse(cancha.isTechada());
        assertTrue(mesa.isTechada());
        assertTrue(cancha.getReservas().isEmpty());
    }

    @Test
    void bloquearImpideReservarEnEseHorario() {
        cancha.bloquear(hora(10, 0), hora(12, 0));

        assertTrue(cancha.estaOcupada(hora(11, 0), hora(11, 30)));
        assertFalse(cancha.estaOcupada(hora(12, 0), hora(13, 0)));
        Reserva r = new Reserva(hora(11, 0), hora(12, 0), 2, "SENCILLOS", ana, cancha);
        assertThrows(ClubException.class, () -> cancha.agregarReserva(r));
    }

    @Test
    void bloquearRechazaHorariosInvalidosOCruzados() {
        assertThrows(ClubException.class, () -> cancha.bloquear(null, hora(11, 0)));
        assertThrows(ClubException.class, () -> cancha.bloquear(hora(10, 0), null));
        assertThrows(ClubException.class, () -> cancha.bloquear(hora(11, 0), hora(10, 0)));

        cancha.agregarReserva(new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, cancha));
        assertThrows(ClubException.class, () -> cancha.bloquear(hora(10, 30), hora(11, 30)));
    }

    @Test
    void agregarReservaRechazaNulaAjenaYModalidadInvalida() {
        Instalacion otra = new Instalacion("Cancha Tenis 2", "Cancha de tenis", 4, false);
        Reserva deOtra = new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, otra);
        Reserva conTresJugadores = new Reserva(hora(10, 0), hora(11, 0), 3, "SENCILLOS", ana, cancha);

        assertThrows(ClubException.class, () -> cancha.agregarReserva(null));
        assertThrows(ClubException.class, () -> cancha.agregarReserva(deOtra));
        assertThrows(ClubException.class, () -> cancha.agregarReserva(conTresJugadores));
    }

    @Test
    void aceptaModalidadRechazaValoresNulosYCapacidadExcedida() {
        assertFalse(cancha.aceptaModalidad(null, 2));
        assertFalse(cancha.aceptaModalidad("SENCILLOS", 0));
        assertFalse(mesa.aceptaModalidad("SENCILLOS", 4));
        assertTrue(mesa.aceptaModalidad("sencillos", 2));
    }

    // ---------- Reserva ----------

    @Test
    void reservaEstaActivaSoloDentroDeSuHorario() {
        Reserva r = new Reserva(hora(10, 0), hora(11, 0), 2, " sencillos ", ana, cancha);

        assertTrue(r.estaActivaEn(hora(10, 0)));
        assertTrue(r.estaActivaEn(hora(10, 59)));
        assertFalse(r.estaActivaEn(hora(11, 0)));
        assertFalse(r.estaActivaEn(hora(9, 59)));
        assertFalse(r.estaActivaEn(null));
    }

    @Test
    void reservaGuardaSusDatosYNormalizaLaModalidad() {
        Reserva r = new Reserva(hora(10, 0), hora(11, 0), 2, " sencillos ", ana, cancha);

        assertEquals("SENCILLOS", r.getModalidad());
        assertEquals(hora(10, 0), r.getInicio());
        assertEquals(hora(11, 0), r.getFin());
        assertEquals(2, r.getNumeroJugadores());
        assertEquals(ana, r.getSocio());
        assertEquals(cancha, r.getInstalacion());
        assertThrows(ClubException.class, () -> new Reserva(null, hora(11, 0), 2, "SENCILLOS", ana, cancha));
        assertThrows(ClubException.class, () -> new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, null));
    }

    // ---------- DisciplinaIndividual ----------

    @Test
    void disciplinaRechazaNombreVacio() {
        assertThrows(ClubException.class, () -> new DisciplinaIndividual(" ", 1));
        assertThrows(ClubException.class, () -> new DisciplinaIndividual(null, 1));
    }

    @Test
    void disciplinaExponeSusDatos() {
        assertEquals("Tenis", tenis.getNombre());
        assertEquals(1, tenis.getMaxInstalacionesSimultaneas());
        assertEquals(1, tenis.getInstalaciones().size());
        assertEquals(3, tenis.getInscripciones().size());
        assertTrue(tenis.tieneInstalacion(cancha));
        assertFalse(tenis.tieneInstalacion(mesa));
    }

    @Test
    void registrarInscripcionRechazaNulaAjenaYRepetida() {
        DisciplinaIndividual padel = new DisciplinaIndividual("Pádel", 1);
        InscripcionIndividual deOtraDisciplina = new InscripcionIndividual(ana, padel, "Principiante");
        InscripcionIndividual repetida = new InscripcionIndividual(ana, tenis, "Principiante");

        assertThrows(ClubException.class, () -> tenis.registrarInscripcion(null));
        assertThrows(ClubException.class, () -> tenis.registrarInscripcion(deOtraDisciplina));
        assertThrows(ClubException.class, () -> tenis.registrarInscripcion(repetida));
    }

    @Test
    void getInscripcionDevuelveNullSiNoEstaInscrito() {
        Socio diego = new Socio("diego", "1234", 20);

        assertNull(tenis.getInscripcion(diego));
        assertNotNull(tenis.getInscripcion(ana));
        assertFalse(tenis.estaInscrito(diego));
    }

    @Test
    void esDeLosMejoresSoloParaElVeintePorCientoSuperior() {
        Socio diego = new Socio("diego", "1234", 20);

        assertTrue(tenis.esDeLosMejores(carla));      // 1500, el más alto
        assertFalse(tenis.esDeLosMejores(ana));       // 1000, hay alguien por encima
        assertFalse(tenis.esDeLosMejores(null));
        assertFalse(tenis.esDeLosMejores(diego));     // no está inscrito
    }

    // ---------- InscripcionIndividual ----------

    @Test
    void inscripcionRechazaSocioODisciplinaNulos() {
        assertThrows(ClubException.class, () -> new InscripcionIndividual(null, tenis, "Principiante"));
        assertThrows(ClubException.class, () -> new InscripcionIndividual(ana, null, "Principiante"));
        assertThrows(ClubException.class, () -> new InscripcionIndividual(ana, tenis, null));
    }

    @Test
    void inscripcionExponeSusDatosYElEloInicialDependeDelNivel() {
        InscripcionIndividual ins = ana.getInscripcion(tenis);

        assertEquals(ana, ins.getSocio());
        assertEquals(tenis, ins.getDisciplina());
        assertEquals("PRINCIPIANTE", ins.getNivel());
        assertEquals(1000, InscripcionIndividual.eloInicialPara("Principiante"));
        assertEquals(1250, InscripcionIndividual.eloInicialPara("intermedio"));
        assertEquals(1500, InscripcionIndividual.eloInicialPara("AVANZADO"));
    }

    @Test
    void nivelCompatibleRechazaNuloYOtraDisciplina() {
        DisciplinaIndividual padel = new DisciplinaIndividual("Pádel", 1);
        Socio ines = new Socio("ines", "1234", 20);
        ines.inscribirseEnDisciplina(padel, "Principiante");

        assertFalse(ana.getInscripcion(tenis).esNivelCompatible(null));
        assertFalse(ana.getInscripcion(tenis).esNivelCompatible(ines.getInscripcion(padel)));
    }

    // ---------- PuntajeRanking ----------

    @Test
    void rankingRechazaDatosInvalidos() {
        assertThrows(ClubException.class, () -> new PuntajeRanking(null, tenis, 1000));
        assertThrows(ClubException.class, () -> new PuntajeRanking(ana, null, 1000));
        assertThrows(ClubException.class, () -> new PuntajeRanking(ana, tenis, -1));
    }

    @Test
    void rankingExponeSusDatosYActualizaElNivel() {
        PuntajeRanking ranking = ana.obtenerRanking(tenis);

        assertEquals(ana, ranking.getSocio());
        assertEquals(tenis, ranking.getDisciplina());
        for (int i = 0; i < 7; i++) {
            ranking.actualizar(true);          // 1000 + 7 * 15 = 1105
        }
        assertEquals("INTERMEDIO", ana.getInscripcion(tenis).getNivel());
    }

    @Test
    void obtenerRankingFallaSiElSocioNoEstaInscrito() {
        Socio diego = new Socio("diego", "1234", 20);

        assertThrows(ClubException.class, () -> diego.obtenerRanking(tenis));
        assertThrows(ClubException.class, () -> diego.obtenerRanking(null));
    }

    // ---------- PartidoPractica ----------

    @Test
    void partidoPracticaRechazaDatosNulos() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);

        assertThrows(ClubException.class, () -> new PartidoPractica(null, ana, bruno, fecha));
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, null, bruno, fecha));
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, ana, null, fecha));
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, ana, bruno, null));
    }

    @Test
    void partidoPracticaExponeSusDatos() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        PartidoPractica partido = new PartidoPractica(tenis, ana, bruno, fecha);

        assertEquals(2, partido.getJugadores().size());
        assertEquals(tenis, partido.getDisciplina());
        assertEquals(fecha, partido.getFecha());
        assertTrue(partido.getEstadisticas().isEmpty());
        assertFalse(partido.isJugado());
    }

    @Test
    void estadisticasSoloParaJugadoresDelPartidoYUnaPorJugador() {
        PartidoPractica partido = new PartidoPractica(tenis, ana, bruno, LocalDate.of(2026, 11, 20));
        EstadisticaTenisPadel deAna = new EstadisticaTenisPadel(ana, 2, 12, 3, 5);

        partido.agregarEstadistica(deAna);

        assertEquals(1, partido.getEstadisticas().size());
        assertThrows(ClubException.class, () -> partido.agregarEstadistica(null));
        assertThrows(ClubException.class,
                () -> partido.agregarEstadistica(new EstadisticaTenisPadel(carla, 1, 1, 1, 1)));
        assertThrows(ClubException.class,
                () -> partido.agregarEstadistica(new EstadisticaTenisPadel(ana, 1, 1, 1, 1)));
    }

    @Test
    void actualizarRankingRechazaGanadorNulo() {
        PartidoPractica partido = new PartidoPractica(tenis, ana, bruno, LocalDate.of(2026, 11, 20));

        assertThrows(ClubException.class, () -> partido.actualizarRanking(null));
        partido.actualizarRanking(ana);
        assertTrue(partido.isJugado());
    }

    // ---------- Estadísticas ----------

    @Test
    void estadisticaTenisPadelGuardaYModificaSusValores() {
        EstadisticaTenisPadel e = new EstadisticaTenisPadel(ana, 2, 12, 3, 5);

        assertEquals(ana, e.getJugador());
        assertEquals(2, e.getSets());
        assertEquals(12, e.getGames());
        assertEquals(3, e.getAces());
        assertEquals(5, e.getErroresNoForzados());

        e.setSets(3);
        e.setGames(18);
        e.setAces(4);
        e.setErroresNoForzados(2);

        assertEquals(3, e.getSets());
        assertEquals(18, e.getGames());
        assertEquals(4, e.getAces());
        assertEquals(2, e.getErroresNoForzados());
    }

    @Test
    void estadisticaTenisMesaGuardaYModificaSusPuntos() {
        EstadisticaTenisMesa e = new EstadisticaTenisMesa(ana, 3, 55);

        assertEquals(3, e.getSets());
        assertEquals(55, e.getPuntosTotales());

        e.setPuntosTotales(60);
        assertEquals(60, e.getPuntosTotales());
    }
}