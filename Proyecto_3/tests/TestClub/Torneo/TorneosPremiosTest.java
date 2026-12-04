
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Excepciones.ClubException;
import Usuarios.Entrenador;
import Usuarios.Socio;
import Torneos.Torneo;
import Torneos.TipoTorneo;
import Torneos.Modalidad;
import Torneos.EstadoTorneo;
import Torneos.EncuentroTorneo;
import Torneos.TipoCupo;


class TorneoPremiosTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 16);
    private static final double DELTA = 0.001;

    private Socio s1;
    private Socio s2;
    private Entrenador coach;

    @BeforeEach
    void preparar() {
        s1 = new Socio("s1", "x", 20);
        s2 = new Socio("s2", "x", 21);
        coach = new Entrenador("coach", "x", "C1");
    }

    private Torneo recreativo(int cupos) {
        return new Torneo("Rec", TipoTorneo.recreativo, Modalidad.INDIVIDUAL, "Tenis", "Intermedio", cupos, 0, LUNES, 50000);
    }

    private Torneo competitivo(int cupos) {
        return new Torneo("Comp", TipoTorneo.competitivo, Modalidad.INDIVIDUAL, "Tenis", "Intermedio", cupos, 100000, LUNES, 0);
    }

    @Test
    void elBonoDelRecreativoTieneElValorConfigurado() {
        assertEquals(50000, recreativo(4).getValorBono(), DELTA);
        assertEquals(0, competitivo(4).getValorBono(), DELTA);
    }

    @Test
    void elGanadorSocioDeUnRecreativoRecibeElBono() {
        Torneo t = recreativo(4);
        t.inscribirElJugador(s1, null, false);
        t.inscribirElJugador(s2, null, false);
        t.iniciar();
        t.finalizarTorneo(s1, null);
        assertEquals(1, s1.getBonosDisponibles().size());
        assertEquals(50000, s1.getBonosDisponibles().get(0).getValor(), DELTA);
        assertFalse(s1.getBonosDisponibles().get(0).isUsado());
        assertTrue(s2.getBonosDisponibles().isEmpty());
        assertEquals(EstadoTorneo.FINALIZADO, t.getEstado());
    }

    @Test
    void ambosDeUnaParejaGanadoraRecibenBono() {
        Torneo t = new Torneo("Dobles", TipoTorneo.recreativo, Modalidad.DOBLES, "Tenis", "Avanzado", 4, 0, LUNES, 30000);
        Socio s3 = new Socio("s3", "x", 22);
        Socio s4 = new Socio("s4", "x", 23);
        t.inscribirElJugador(s1, s2, false);
        t.inscribirElJugador(s3, s4, false);
        t.iniciar();
        t.finalizarTorneo(s2, null);
        assertEquals(1, s1.getBonosDisponibles().size());
        assertEquals(1, s2.getBonosDisponibles().size());
        assertTrue(s3.getBonosDisponibles().isEmpty());
    }

    @Test
    void elCompetitivoPagaEfectivoSegunLoRecaudado() {
        Torneo t = competitivo(4);
        t.inscribirElJugador(s1, null, false);
        t.inscribirElJugador(s2, null, false);
        t.iniciar();
        t.finalizarTorneo(s1, null);
        assertEquals(200000, t.calcularRecaudo(), DELTA);
        assertEquals(160000, t.getPremioEntregado(), DELTA);
        assertTrue(s1.getBonosDisponibles().isEmpty());
    }

    @Test
    void unEmpleadoGanadorNoRecibePremioEnEfectivo() {
        Torneo t = competitivo(4);
        t.inscribirElJugador(coach, null, false);
        t.inscribirElJugador(s1, null, false);
        assertEquals(0, t.buscarinscrip(coach).getTarifaPagada(), DELTA);
        t.iniciar();
        t.finalizarTorneo(coach, null);
        assertEquals(0, t.getPremioEntregado(), DELTA);
        assertTrue(t.getPremios().isEmpty());
    }

    @Test
    void soloSeFinalizaUnTorneoEnCurso() {
        Torneo t = recreativo(4);
        t.inscribirElJugador(s1, null, false);
        t.inscribirElJugador(s2, null, false);
        assertThrows(ClubException.class, () -> t.finalizarTorneo(s1, null));
    }

    @Test
    void elGanadorDebeEstarInscrito() {
        Torneo t = recreativo(4);
        t.inscribirElJugador(s1, null, false);
        t.inscribirElJugador(s2, null, false);
        t.iniciar();
        assertThrows(ClubException.class, () -> t.finalizarTorneo(new Socio("otro", "x", 30), null));
    }

    @Test
    void elCupoPreferencialSoloLoTomaQuienEstaEnElRanking() {
        Torneo t = recreativo(5); // 1 cupo preferencial y 4 regulares
        assertEquals(1, t.getCuposPreferenciales());
        assertEquals(TipoCupo.preferencial, t.inscribirElJugador(s1, null, true).getTipoCupo());
        assertEquals(TipoCupo.regular, t.inscribirElJugador(s2, null, true).getTipoCupo());
    }

    @Test
    void losCuposPreferencialesSinUsarSeLiberanComoRegularesAntesDeIniciar() {
        Torneo t = recreativo(5);
        for (int i = 1; i <= 4; i++) {
            t.inscribirElJugador(new Socio("r" + i, "x", 20), null, false);
        }
        Socio ultimo = new Socio("ultimo", "x", 20);
        assertThrows(ClubException.class, () -> t.inscribirElJugador(ultimo, null, false));
        t.liberarCuposPreferenciales();
        assertEquals(TipoCupo.regular, t.inscribirElJugador(ultimo, null, false).getTipoCupo());
        assertEquals(0, t.getCuposLibres());
    }

    @Test
    void salirseDelTorneoLiberaElCupo() {
        Torneo t = recreativo(4);
        t.inscribirElJugador(s1, null, false);
        assertEquals(3, t.getCuposLibres());
        t.retirarJugador(s1);
        assertEquals(4, t.getCuposLibres());
    }

    @Test
    void losEncuentrosAlimentanLaTablaDePosiciones() {
        Torneo t = recreativo(4);
        t.inscribirElJugador(s1, null, false);
        t.inscribirElJugador(s2, null, false);
        assertThrows(ClubException.class, () -> t.programarEncuentro(t.buscarinscrip(s1), t.buscarinscrip(s2)));
        t.iniciar();
        EncuentroTorneo e = t.programarEncuentro(t.buscarinscrip(s1), t.buscarinscrip(s2));
        assertFalse(e.isJugado());
        t.registrarResultado(e.getNumero(), 6, 3);
        assertTrue(e.isJugado());
        assertEquals(s1.getLogin(), t.getPosiciones().get(0).getInscripcion().getNombre());
        assertEquals(3, t.getPosiciones().get(0).getPuntos());
        assertThrows(ClubException.class, () -> t.registrarResultado(e.getNumero(), 1, 0));
        assertThrows(ClubException.class, () -> t.registrarResultado(99, 1, 0));
        assertFalse(t.getHistorialEncuentros().isEmpty());
    }

    @Test
    void estudiantesYPersonasExternasPuedenParticiparYGanar() {
        Usuarios.Estudiante est = new Usuarios.Estudiante("est1", "x", "202012345");
        Usuarios.PersonaExterna ext = new Usuarios.PersonaExterna("ext1", "x", "ext1@correo.com");
        Torneo t = competitivo(4);
        t.inscribirElJugador(est, null, false);
        t.inscribirElJugador(ext, null, false);
        assertEquals(100000, t.buscarinscrip(est).getTarifaPagada(), DELTA);
        t.iniciar();
        t.finalizarTorneo(ext, null);
        assertEquals(160000, t.getPremioEntregado(), DELTA);
        assertEquals("ext1", t.getPremios().get(0).getGanador().getLogin());
    }

    @Test
    void estudianteYExternoExigenSusDatos() {
        assertThrows(ClubException.class, () -> new Usuarios.Estudiante("e", "x", " "));
        assertThrows(ClubException.class, () -> new Usuarios.PersonaExterna("p", "x", ""));
    }
}
