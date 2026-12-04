package Paneles;

import java.util.List;

import Torneos.Torneo;
import TiendaCafeteria.Venta;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;
import Interfaz.Descripcion;
import Interfaz.Opciones;

// panel base en los usuarios y en otras secciones 
public final class PanelesComunes {

    private PanelesComunes() {
    }

    private static List<Opciones> torneos(Club club) {
        return Opciones.de(club.getTorneos(), Descripcion::torneo);
    }

    public static PanelTabla<Torneo> verTorneos(Club club) {
        return new PanelTabla<Torneo>("Torneos", club::getTorneos)
                .columna("Nombre", Torneo::getNombre)
                .columna("Tipo", Torneo::getTipo)
                .columna("Modalidad", Torneo::getModalidad)
                .columna("Deporte", t -> t.getDeporte() + " " + t.getCategoria())
                .columna("Fecha", Torneo::getFecha)
                .columna("Estado", Torneo::getEstado)
                .columna("Inscritos", t -> t.getInscripciones().size() + " / " + t.getCupos())
                .columna("Tarifa", t -> t.getTarifa() == 0 ? "Gratis" : Descripcion.pesos(t.getTarifa()))
                .comoPagina("Todos los torneos del club. Haz clic en un encabezado para ordenar.");
    }

    /** Inscripción individual o de dobles. Las reglas (cupos, turnos, estado del torneo) las valida {@code Torneo}. */
    public static PanelFormulario inscribirseEnTorneo(Club club, Usuario usuario) {
        return new PanelFormulario("Inscribirme a un torneo",
                "Los torneos de equipos los inscribe el administrador. En dobles escribe el login de tu pareja.",
                "Inscribirme", f -> {
                    Torneo torneo = f.leerOpcion("torneo", Torneo.class);
                    Usuario companero = null;
                    String loginPareja = f.leerTextoOpcional("pareja");
                    if (loginPareja != null) {
                        companero = club.buscarUsuario(loginPareja);
                        if (companero == null) {
                            throw new IllegalArgumentException("No existe un usuario con el login \"" + loginPareja + "\".");
                        }
                    }
                    boolean mejorRanking = usuario instanceof Socio && club.esMejorRanking(torneo, usuario, companero);
                    torneo.inscribirElJugador(usuario, companero, mejorRanking);
                    return "Quedaste inscrito en " + torneo.getNombre() + ".";
                })
                .agregarCombo("torneo", "Torneo", () -> torneos(club))
                .agregarTexto("pareja", "Login de tu pareja (solo dobles)");
    }

    public static PanelFormulario retirarseDeTorneo(Club club, Usuario usuario) {
        return new PanelFormulario("Retirarme de un torneo", "Al retirarte se libera tu cupo.", "Retirarme", f -> {
            Torneo torneo = f.leerOpcion("torneo", Torneo.class);
            torneo.retirarJugador(usuario);
            return "Te retiraste de " + torneo.getNombre() + ". Se liberó tu cupo.";
        }).agregarCombo("torneo", "Torneo", () -> torneos(club));
    }

    public static PanelFormulario historialDeCompras(Usuario usuario) {
        return new PanelFormulario("Mi historial de compras y puntos", null, "Actualizar",
                f -> "Tienes " + usuario.getPuntosFidelidad() + " puntos.\n\n"
                        + Descripcion.lista(usuario.getHistorialCompras(), "Aún no tienes compras.",
                                (Venta v) -> Descripcion.venta(v)))
                .ejecutarAlMostrar();
    }
}