package Interfaz;

import Paneles.PanelesComunes;
import Usuarios.Estudiante;
import Usuarios.PersonaExterna;
import Usuarios.Usuario;
import club.Club;

/**
 * Ventana para estudiantes de la universidad y personas externas (P2: "Podrán participar en los torneos
 * internos los estudiantes matriculados en la universidad del club, así como cualquier persona externa").
 * No son socios: solo pueden ver torneos, inscribirse y retirarse.
 */
public class VentanaParticipante extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    public VentanaParticipante(SesionClub sesion, Usuario participante) {
        super(sesion, participante, rol(participante));
        Club club = sesion.getClub();

        agregarOpcion("Torneos", "Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Torneos", "Inscribirme a un torneo", PanelesComunes.inscribirseEnTorneo(club, participante));
        agregarOpcion("Torneos", "Retirarme de un torneo", PanelesComunes.retirarseDeTorneo(club, participante));
        abrir();
    }

    private static String rol(Usuario u) {
        if (u instanceof Estudiante) {
            return "Estudiante";
        }
        if (u instanceof PersonaExterna) {
            return "Persona externa";
        }
        return "Participante";
    }
}