package Interfaz;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import DeporteIndividual.Instalacion;
import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Partidos.Partido;
import Usuarios.Empleado;
import Usuarios.Entrenador;
import Usuarios.Fisioterapeuta;
import Usuarios.Socio;
import Usuarios.SugerenciaProducto;
import Usuarios.Turno;
import club.Club;

// las opciones de turnos, sugerencias, tienda y torneos,el entrenador y el fisioterapeuta suman las suyas, igual que en el menú de consola.
public class VentanaEmpleado extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Empleado empleado;

    public VentanaEmpleado(Sesion sesion, Empleado empleado) {
        super(sesion, empleado, rol(empleado));
        this.club = sesion.getClub();
        this.empleado = empleado;

        agregarOpcion("Ver mis turnos", verTurnos());
        agregarOpcion("Solicitar un cambio de turno", cambioDeTurno());
        agregarOpcion("Sugerir un producto nuevo", sugerir());
        agregarOpcion("Ver mis sugerencias", verSugerencias());
        agregarOpcion("Comprar en la tienda", new PanelCompraTienda(club, empleado));
        agregarOpcion("Mi historial de compras y puntos", PanelesComunes.historialDeCompras(empleado));
        agregarOpcion("Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Inscribirme a un torneo", PanelesComunes.inscribirseEnTorneo(club, empleado));
        agregarOpcion("Retirarme de un torneo", PanelesComunes.retirarseDeTorneo(club, empleado));
        if (empleado instanceof Entrenador) {
            Entrenador e = (Entrenador) empleado;
            agregarOpcion("Programar una sesión", programarSesion(e));
            agregarOpcion("Convocar jugadores", convocar(e));
            agregarOpcion("Ver mis sesiones", verSesiones(e));
            agregarOpcion("Registrar asistencia", asistencia(e));
            agregarOpcion("Registrar evaluación de desempeño", evaluacion(e));
            agregarOpcion("Registrar tarjeta en un partido", tarjeta(e));
        } else if (empleado instanceof Fisioterapeuta) {
            Fisioterapeuta f = (Fisioterapeuta) empleado;
            agregarOpcion("Registrar evaluación física", evaluacionFisica(f));
            agregarOpcion("Consultar historial médico", historialMedico(f));
        }
        abrir();
    }

    private static String rol(Empleado e) {
        if (e instanceof Entrenador) {
            return "Entrenador";
        }
        if (e instanceof Fisioterapeuta) {
            return "Fisioterapeuta";
        }
        return "Empleado";
    }


    private PanelFormulario verTurnos() {
        return new PanelFormulario("Mis turnos", null, "Actualizar",
                f -> Descripciones.lista(empleado.getTurnos(), "No tienes turnos asignados.", Descripciones::turno))
                .ejecutarAlMostrar();
    }

    private PanelFormulario cambioDeTurno() {

    }}