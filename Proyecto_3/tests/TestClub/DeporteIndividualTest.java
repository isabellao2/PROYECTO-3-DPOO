

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import DeporteIndividual.EstadisticaTenisMesa;
import DeporteIndividual.EstadisticaTenisPadel;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.InscripcionIndividual;
import DeporteIndividual.Instalacion;
import DeporteIndividual.PartidoPractica;
import DeporteIndividual.PuntajeRanking;
import DeporteIndividual.Reserva;
import Excepciones.ClubException;
import Usuarios.Socio;


class DeporteIndividualTest {

    private Instalacion t1;
    private Instalacion t2;
    private Instalacion p1;
    private DisciplinaIndividual tenis;   
    private DisciplinaIndividual padel;
    private Socio ana;     
    private Socio bruno;   
    private Socio carla;   

    @BeforeEach
    void preparar() {
        t1 = new Instalacion("Cancha Tenis 1", "Cancha de tenis", 4, false);
        t2 = new Instalacion("Cancha Tenis 2", "Cancha de tenis", 4, false);
        p1 = new Instalacion("Cancha Padel 1", "Cancha de pádel", 4, false);
        tenis = new DisciplinaIndividual("Tenis", 1);
        tenis.agregarInstalacion(t1);
        tenis.agregarInstalacion(t2);
        padel = new DisciplinaIndividual("Pádel", 2);
        padel.agregarInstalacion(p1);

        ana = new Socio("ana", "1234", 20);
        bruno = new Socio("bruno", "1234", 21);
        carla = new Socio("carla", "1234", 22);
        ana.inscribirseEnDisciplina(tenis, "Principiante");
        ana.inscribirseEnDisciplina(padel, "Principiante");
        bruno.inscribirseEnDisciplina(tenis, "Principiante");
        carla.inscribirseEnDisciplina(tenis, "Avanzado");
    }

    private LocalDateTime hora(int hora, int minuto) {
        return LocalDateTime.of(2026, 11, 20, hora, minuto);
    }


    //Instalacion y Reserva

    @Test
    void modalidadesSegunJugadores() {
        assertTrue(t1.aceptaModalidad("SENCILLOS", 2));
        assertFalse(t1.aceptaModalidad("SENCILLOS", 3));
        assertTrue(t1.aceptaModalidad("DOBLES", 4));
        assertFalse(t1.aceptaModalidad("DOBLES", 5));
        assertFalse(t1.aceptaModalidad("TRIPLES", 2));
        Instalacion mesa = new Instalacion("Mesa 1", "Mesa de tenis de mesa", 2, true);
        assertFalse(mesa.aceptaModalidad("DOBLES", 4));
    }

    @Test
    void bebidaCalienteSoloSeRestringeEnPadelYMesaTechada() {
        assertTrue(p1.restringeBebidaCaliente());
        assertTrue(new Instalacion("M1", "Mesa de tenis de mesa", 2, true).restringeBebidaCaliente());
        assertFalse(new Instalacion("M2", "Mesa de tenis de mesa", 2, false).restringeBebidaCaliente());
        assertFalse(t1.restringeBebidaCaliente());
    }

    @Test
    void reservaOcupaSoloSuHorarioYNoAdmiteCruces() {
        t1.agregarReserva(new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, t1));

        assertTrue(t1.estaOcupada(hora(10, 30), hora(11, 30)));
        assertFalse(t1.estaOcupada(hora(11, 0), hora(12, 0)));
        Reserva cruzada = new Reserva(hora(10, 30), hora(11, 30), 2, "SENCILLOS", bruno, t1);
        assertThrows(ClubException.class, () -> t1.agregarReserva(cruzada));
    }

    @Test
    void reservaConDatosInvalidosSeRechaza() {
        assertThrows(ClubException.class, () -> new Reserva(hora(11, 0), hora(10, 0), 2, "SENCILLOS", ana, t1));
        assertThrows(ClubException.class, () -> new Reserva(hora(10, 0), hora(11, 0), 0, "SENCILLOS", ana, t1));
        assertThrows(ClubException.class, () -> new Reserva(hora(10, 0), hora(11, 0), 2, " ", ana, t1));
        assertThrows(ClubException.class, () -> new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", null, t1));
    }


    // DisciplinaIndividual
    @Test
    void maximoDeInstalacionesSimultaneas() {
        t1.agregarReserva(new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, t1));

        assertTrue(tenis.alcanzoMaximoSimultaneas(hora(10, 0), hora(11, 0)));
        assertFalse(tenis.alcanzoMaximoSimultaneas(hora(11, 0), hora(12, 0)));

        DisciplinaIndividual conDosPermitidas = new DisciplinaIndividual("Tenis B", 2);
        conDosPermitidas.agregarInstalacion(t1);
        conDosPermitidas.agregarInstalacion(t2);
        assertFalse(conDosPermitidas.alcanzoMaximoSimultaneas(hora(10, 0), hora(11, 0)));
    }

    @Test
    void disciplinaNoAceptaInstalacionesNulasNiRepetidas() {
        assertThrows(ClubException.class, () -> tenis.agregarInstalacion(null));
        assertThrows(ClubException.class, () -> tenis.agregarInstalacion(t1));
        assertThrows(ClubException.class, () -> new DisciplinaIndividual("Tenis", 0));
    }

    
    //InscripcionIndividual, PuntajeRanking y PartidoPractica
   
    @Test
    void nivelInvalidoSeRechazaYSeNormalizaAMayusculas() {
        assertThrows(ClubException.class, () -> new InscripcionIndividual(ana, tenis, "Experto"));
        assertEquals("INTERMEDIO", new InscripcionIndividual(ana, tenis, "intermedio").getNivel());
    }

    @Test
    void compatiblesSiSonDelMismoNivelOContiguos() {
        InscripcionIndividual principiante = ana.getInscripcion(tenis);
        InscripcionIndividual otroPrincipiante = bruno.getInscripcion(tenis);
        InscripcionIndividual avanzado = carla.getInscripcion(tenis);
        InscripcionIndividual intermedio = new InscripcionIndividual(new Socio("d", "1234", 20), tenis, "Intermedio");

        assertTrue(principiante.esNivelCompatible(otroPrincipiante));
        assertTrue(principiante.esNivelCompatible(intermedio));
        assertTrue(intermedio.esNivelCompatible(avanzado));
        assertFalse(principiante.esNivelCompatible(avanzado));
    }

    @Test
    void nivelCambiaSegunElElo() {
        InscripcionIndividual ins = ana.getInscripcion(tenis);

        ins.actualizarNivelPorElo(1099);
        assertEquals("PRINCIPIANTE", ins.getNivel());
        ins.actualizarNivelPorElo(1100);
        assertEquals("INTERMEDIO", ins.getNivel());
        ins.actualizarNivelPorElo(1400);
        assertEquals("AVANZADO", ins.getNivel());
    }

    @Test
    void eloSumaRestaYNuncaBajaDeCero() {
        PuntajeRanking ranking = ana.obtenerRanking(tenis);
        assertEquals(1000, ranking.getElo());

        ranking.actualizar(true);
        assertEquals(1015, ranking.getElo());
        ranking.actualizar(false);
        ranking.actualizar(false);
        assertEquals(985, ranking.getElo());

        PuntajeRanking casiCero = new PuntajeRanking(ana, tenis, 10);
        casiCero.actualizar(false);
        assertEquals(0, casiCero.getElo());
    }

    @Test
    void partidoPracticaValidaInscripcionNivelesYRival() {
        LocalDate fecha = LocalDate.of(2026, 11, 20);
        Socio diego = new Socio("diego", "1234", 20);   

        assertTrue(new PartidoPractica(tenis, ana, bruno, fecha).puedeJugarse());
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, ana, carla, fecha));
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, ana, ana, fecha));
        assertThrows(ClubException.class, () -> new PartidoPractica(tenis, ana, diego, fecha));
    }

    @Test
    void resultadoDelPartidoActualizaElRankingUnaSolaVez() {
        PartidoPractica partido = new PartidoPractica(tenis, ana, bruno, LocalDate.of(2026, 11, 20));

        assertThrows(ClubException.class, () -> partido.actualizarRanking(carla)); 
        partido.actualizarRanking(ana);

        assertEquals(1015, ana.obtenerRanking(tenis).getElo());
        assertEquals(985, bruno.obtenerRanking(tenis).getElo());
        assertThrows(ClubException.class, () -> partido.actualizarRanking(bruno));
    }

    // RF01: inscribirse a una disciplina individual con un nivel
    @Test
    void inscripcionGuardaNivelYRankingInicial() {
        assertTrue(tenis.estaInscrito(ana));
        assertEquals("PRINCIPIANTE", ana.getInscripcion(tenis).getNivel());
        assertEquals(1000, ana.obtenerRanking(tenis).getElo());
        assertEquals(1500, carla.obtenerRanking(tenis).getElo());
    }

    @Test
    void inscripcionNoSePuedeHacerDosVecesNiConNivelInvalido() {
        assertThrows(ClubException.class, () -> ana.inscribirseEnDisciplina(tenis, "Intermedio"));
        assertThrows(ClubException.class, () -> bruno.inscribirseEnDisciplina(padel, "Experto"));
        assertFalse(padel.estaInscrito(bruno));
    }

  
    // RF05 / HU-06: reservar una instalación individual
    @Test
    void reservaAprobadaMarcaLaInstalacionOcupada() {
        ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 2, "SENCILLOS");

        assertEquals(1, ana.getReservas().size());
        assertTrue(t1.estaOcupada(hora(10, 0), hora(11, 0)));
    }

    @Test
    void seRechazaSiLaInstalacionYaEstaReservada() {
        ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 2, "SENCILLOS");

        assertThrows(ClubException.class,
                () -> bruno.reservarInstalacion(t1, hora(10, 30), hora(11, 30), 2, "SENCILLOS"));
        assertTrue(bruno.getReservas().isEmpty());
    }

    @Test
    void seRechazaSiSeAlcanzoElMaximoSimultaneo() {
        ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 2, "SENCILLOS");

        assertThrows(ClubException.class,
                () -> bruno.reservarInstalacion(t2, hora(10, 0), hora(11, 0), 2, "SENCILLOS"));

 
        bruno.reservarInstalacion(t2, hora(11, 0), hora(12, 0), 2, "SENCILLOS");
        assertEquals(1, bruno.getReservas().size());
    }

    @Test
    void hu06_sinInscripcionHorarioOModalidadInvalidosSeRechaza() {
        assertThrows(ClubException.class,
                () -> bruno.reservarInstalacion(p1, hora(10, 0), hora(11, 0), 2, "SENCILLOS")); 
        assertThrows(ClubException.class,
                () -> ana.reservarInstalacion(t1, hora(11, 0), hora(10, 0), 2, "SENCILLOS"));   
        assertThrows(ClubException.class,
                () -> ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 3, "SENCILLOS"));  
        assertTrue(ana.getReservas().isEmpty());
    }

    @Test
    void hu06_unSocioNoPuedeTenerDosReservasQueSeCruzan() {
        ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 2, "SENCILLOS");

        assertThrows(ClubException.class,
                  () -> ana.reservarInstalacion(p1, hora(10, 30), hora(11, 30), 4, "DOBLES"));
        assertEquals(1, ana.getReservas().size());
    }

    // Restricción de bebida caliente (compra seguida de reserva)
    @Test
    void bebidaCaliente_padelRechazadoTrasUnaCompraReciente() {
        ana.registrarBebidaCaliente(hora(9, 50));

        assertThrows(ClubException.class,
              () -> ana.reservarInstalacion(p1, hora(10, 0), hora(11, 0), 4, "DOBLES"));
        assertTrue(ana.getReservas().isEmpty());
    }

    @Test
    void bebidaCaliente_tenisPermitidoYFueraDeLaVentanaTambien() {
        ana.registrarBebidaCaliente(hora(9, 50));
        ana.reservarInstalacion(t1, hora(10, 0), hora(11, 0), 2, "SENCILLOS");
        assertEquals(1, ana.getReservas().size());

        ana.registrarBebidaCaliente(hora(11, 0));   
        ana.reservarInstalacion(p1, hora(12, 0), hora(13, 0), 4, "DOBLES");
        assertEquals(2, ana.getReservas().size());
    }

    @Test
    void bebidaCaliente_estarJugandoOAPuntoDeEmpezarEnPadelRestringe() {
        ana.reservarInstalacion(p1, hora(10, 0), hora(11, 0), 4, "DOBLES");

        assertTrue(ana.estaEnInstalacionRestringida(hora(10, 30)));
        assertTrue(ana.estaEnInstalacionRestringida(hora(9, 45)));
        assertFalse(ana.estaEnInstalacionRestringida(hora(9, 0)));
        assertFalse(ana.estaEnInstalacionRestringida(hora(11, 0)));
    }


    // RF04: programar un partido de práctica
    @Test
    void practicaValidaReservaLaCanchaYQuedaRegistrada() {
        ana.programarPartidoPractica(bruno, tenis, t1, hora(10, 0), hora(11, 0));

        assertEquals(1, ana.getPartidosPractica().size());
        assertEquals(1, ana.getReservas().size());
        assertTrue(t1.estaOcupada(hora(10, 0), hora(11, 0)));
    }

    @Test
    void nivelesNoCompatiblesSeRechazaYNoQuedaReserva() {
        assertThrows(ClubException.class,
                () -> ana.programarPartidoPractica(carla, tenis, t1, hora(10, 0), hora(11, 0)));

        assertTrue(ana.getReservas().isEmpty());
        assertFalse(t1.estaOcupada(hora(10, 0), hora(11, 0)));
    }

    @Test
    void elRivalYQuienProgramaDebenEstarInscritos() {
        Socio diego = new Socio("diego", "1234", 20);

        assertThrows(ClubException.class,
                () -> ana.programarPartidoPractica(diego, tenis, t1, hora(10, 0), hora(11, 0)));
        assertThrows(ClubException.class,
                () -> bruno.programarPartidoPractica(ana, padel, p1, hora(10, 0), hora(11, 0)));
    }

    @Test
    void elResultadoActualizaElRankingDeAmbos() {
        PartidoPractica partido = ana.programarPartidoPractica(bruno, tenis, t1, hora(10, 0), hora(11, 0));
        partido.actualizarRanking(bruno);

        assertEquals(1015, bruno.obtenerRanking(tenis).getElo());
        assertEquals(985, ana.obtenerRanking(tenis).getElo());
    }
        // ---------- Pruebas adicionales: Instalacion y Reserva ----------

    @Test
    void padelSoloAceptaDoblesConCuatroJugadores() {
        assertTrue(p1.aceptaModalidad("DOBLES", 4));
        assertFalse(p1.aceptaModalidad("DOBLES", 2));
        assertFalse(p1.aceptaModalidad("SENCILLOS", 2));
    }

    @Test
    void practicaEnPadelSeRechazaYNoQuedaReserva() {
        Socio ines = new Socio("ines", "1234", 20);
        ines.inscribirseEnDisciplina(padel, "Principiante");

        assertThrows(ClubException.class,
                () -> ana.programarPartidoPractica(ines, padel, p1, hora(10, 0), hora(11, 0)));
        assertTrue(ana.getReservas().isEmpty());
    }

    @Test
    void instalacionRechazaDatosInvalidos() {
        assertThrows(ClubException.class, () -> new Instalacion(" ", "Cancha de tenis", 4, false));
        assertThrows(ClubException.class, () -> new Instalacion("C", " ", 4, false));
        assertThrows(ClubException.class, () -> new Instalacion("C", "Cancha de tenis", 0, false));
    }

    @Test
    void instalacionExponeSusDatos() {
        Instalacion mesa = new Instalacion("Mesa 1", "Mesa de tenis de mesa", 2, true);

        assertEquals("Cancha Tenis 1", t1.getNombre());
        assertEquals("Cancha de tenis", t1.getTipo());
        assertEquals(4, t1.getCapacidad());
        assertFalse(t1.isTechada());
        assertTrue(mesa.isTechada());
        assertTrue(t1.getReservas().isEmpty());
    }

    @Test
    void bloquearImpideReservarEnEseHorario() {
        t1.bloquear(hora(10, 0), hora(12, 0));

        assertTrue(t1.estaOcupada(hora(11, 0), hora(11, 30)));
        assertFalse(t1.estaOcupada(hora(12, 0), hora(13, 0)));
        Reserva r = new Reserva(hora(11, 0), hora(12, 0), 2, "SENCILLOS", ana, t1);
        assertThrows(ClubException.class, () -> t1.agregarReserva(r));
    }

    @Test
    void bloquearRechazaHorariosInvalidosOCruzados() {
        assertThrows(ClubException.class, () -> t1.bloquear(null, hora(11, 0)));
        assertThrows(ClubException.class, () -> t1.bloquear(hora(10, 0), null));
        assertThrows(ClubException.class, () -> t1.bloquear(hora(11, 0), hora(10, 0)));

        t1.agregarReserva(new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, t1));
        assertThrows(ClubException.class, () -> t1.bloquear(hora(10, 30), hora(11, 30)));
    }

    @Test
    void agregarReservaRechazaNulaAjenaYModalidadInvalida() {
        Reserva deOtra = new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, t2);
        Reserva conTresJugadores = new Reserva(hora(10, 0), hora(11, 0), 3, "SENCILLOS", ana, t1);

        assertThrows(ClubException.class, () -> t1.agregarReserva(null));
        assertThrows(ClubException.class, () -> t1.agregarReserva(deOtra));
        assertThrows(ClubException.class, () -> t1.agregarReserva(conTresJugadores));
    }

    @Test
    void aceptaModalidadRechazaValoresNulosYCapacidadExcedida() {
        Instalacion mesa = new Instalacion("Mesa 1", "Mesa de tenis de mesa", 2, true);

        assertFalse(t1.aceptaModalidad(null, 2));
        assertFalse(t1.aceptaModalidad("SENCILLOS", 0));
        assertFalse(mesa.aceptaModalidad("SENCILLOS", 4));
        assertTrue(mesa.aceptaModalidad("sencillos", 2));
    }

    @Test
    void reservaEstaActivaSoloDentroDeSuHorario() {
        Reserva r = new Reserva(hora(10, 0), hora(11, 0), 2, " sencillos ", ana, t1);

        assertTrue(r.estaActivaEn(hora(10, 0)));
        assertTrue(r.estaActivaEn(hora(10, 59)));
        assertFalse(r.estaActivaEn(hora(11, 0)));
        assertFalse(r.estaActivaEn(hora(9, 59)));
        assertFalse(r.estaActivaEn(null));
    }

    @Test
    void reservaGuardaSusDatosYNormalizaLaModalidad() {
        Reserva r = new Reserva(hora(10, 0), hora(11, 0), 2, " sencillos ", ana, t1);

        assertEquals("SENCILLOS", r.getModalidad());
        assertEquals(hora(10, 0), r.getInicio());
        assertEquals(hora(11, 0), r.getFin());
        assertEquals(2, r.getNumeroJugadores());
        assertEquals(ana, r.getSocio());
        assertEquals(t1, r.getInstalacion());
        assertThrows(ClubException.class, () -> new Reserva(null, hora(11, 0), 2, "SENCILLOS", ana, t1));
        assertThrows(ClubException.class, () -> new Reserva(hora(10, 0), hora(11, 0), 2, "SENCILLOS", ana, null));
    }

    // ---------- Pruebas adicionales: DisciplinaIndividual ----------

    @Test
    void disciplinaRechazaNombreVacio() {
        assertThrows(ClubException.class, () -> new DisciplinaIndividual(" ", 1));
        assertThrows(ClubException.class, () -> new DisciplinaIndividual(null, 1));
    }

    @Test
    void disciplinaExponeSusDatos() {
        assertEquals("Tenis", tenis.getNombre());
        assertEquals(1, tenis.getMaxInstalacionesSimultaneas());
        assertEquals(2, tenis.getInstalaciones().size());
        assertEquals(3, tenis.getInscripciones().size());
        assertTrue(tenis.tieneInstalacion(t1));
        assertFalse(tenis.tieneInstalacion(p1));
    }

    @Test
    void registrarInscripcionRechazaNulaAjenaYRepetida() {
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

    // ---------- Pruebas adicionales: InscripcionIndividual y PuntajeRanking ----------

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
        assertFalse(ana.getInscripcion(tenis).esNivelCompatible(null));
        assertFalse(ana.getInscripcion(tenis).esNivelCompatible(ana.getInscripcion(padel)));
    }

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

    // ---------- Pruebas adicionales: PartidoPractica y estadísticas ----------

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

        partido.agregarEstadistica(new EstadisticaTenisPadel(ana, 2, 12, 3, 5));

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