package Interfaz;

import java.util.List;

import DeporteConjunto.ComposicionEquipo;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
import Partidos.EstadisticaPartido;
import Usuarios.Socio;
import club.Club;

import Paneles.PanelCompraCafeteria;
import Paneles.PanelCompraTienda;
import Paneles.PanelFormulario;
import Paneles.PanelesComunes;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaVoleibol;

// diesnado con un panel por opcion que puede realizar el socio
public class VentanaSocio extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Socio socio;

    public VentanaSocio(SesionClub sesion, Socio socio) {
        super(sesion, socio, "Socio");
        this.club = sesion.getClub();
        this.socio = socio;

        agregarOpcion("Comprar en la tienda", new PanelCompraTienda(club, socio));
        agregarOpcion("Comprar en la cafetería", new PanelCompraCafeteria(club, socio));
        agregarOpcion("Reservar una instalación", reservar());
        agregarOpcion("Inscribirme a una disciplina", inscribirDisciplina());
        agregarOpcion("Inscribirme a un equipo", inscribirEquipo());
        agregarOpcion("Ver si estoy habilitado", habilitacion());
        agregarOpcion("Ver mis estadísticas", estadisticas());
        agregarOpcion("Ver mi historial de compras", PanelesComunes.historialDeCompras(socio));
        agregarOpcion("Ver mis puntos", puntos());
        agregarOpcion("Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Inscribirme a un torneo", PanelesComunes.inscribirseEnTorneo(club, socio));
        agregarOpcion("Retirarme de un torneo", PanelesComunes.retirarseDeTorneo(club, socio));
        abrir();
    }

    private PanelFormulario reservar() {
        return new PanelFormulario("Reservar una instalación",
                "Las reglas de horarios, modalidades y bebidas calientes las valida el sistema.", "Reservar", f -> {
                    Instalacion ins = f.leerOpcion("instalacion", Instalacion.class);
                    socio.reservarInstalacion(ins, f.leerFechaHora("inicio"), f.leerFechaHora("fin"),
                            f.leerEntero("jugadores"), f.leerOpcion("modalidad", String.class));
                    return "Reserva realizada en " + ins.getNombre() + ".";
                })
                .agregarCombo("instalacion", "Instalación", () -> Opciones.de(club.getInstalaciones(),
                        i -> i.getNombre() + " (" + i.getTipo() + ", capacidad " + i.getCapacidad() + ")"))
                .agregarTexto("inicio", "Inicio (AAAA-MM-DDTHH:MM)")
                .agregarTexto("fin", "Fin (AAAA-MM-DDTHH:MM)")
                .agregarCombo("modalidad", "Modalidad", () -> Opciones.textos("SENCILLOS", "DOBLES"))
                .agregarTexto("jugadores", "Número de jugadores");
    }

    private PanelFormulario inscribirDisciplina() {
        return new PanelFormulario("Inscribirme a una disciplina individual", null, "Inscribirme", f -> {
            DisciplinaIndividual d = f.leerOpcion("disciplina", DisciplinaIndividual.class);
            socio.inscribirseEnDisciplina(d, f.leerOpcion("nivel", String.class));
            return "Inscripción realizada en " + d.getNombre() + ".";
        })
                .agregarCombo("disciplina", "Disciplina", () -> Opciones.de(club.getDisciplinas(), DisciplinaIndividual::getNombre));

    }
        private PanelFormulario inscribirEquipo() {
        return new PanelFormulario("Inscribirme a un equipo",
                "Solo puedes estar en un equipo por deporte y debes cumplir la edad de la categoría.", "Inscribirme", f -> {
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    socio.inscribirseEnEquipo(equipo, f.leerTexto("posicion"), f.leerEntero("camiseta"));
                    return "Quedaste inscrito en " + equipo.getNombre() + ".";
                })
                .agregarCombo("equipo", "Equipo", () -> Opciones.de(club.getEquipos(),
                        e -> e.getNombre() + " (" + e.getDeporte().getNombre() + ", " + e.getCategoria().getNombre() + ")"))
                .agregarTexto("posicion", "Posición (ej: portero, delantero)")
                .agregarTexto("camiseta", "Número de camiseta (1 a 99)");
    }

    private PanelFormulario habilitacion() {
        return new PanelFormulario("¿Estoy habilitado para jugar?", null, "Actualizar",
                f -> Descripcion.lista(socio.getComposicion(), "No estás inscrito en ningún equipo.", c -> {
                    DeporteConjunto deporte = c.getEquipo().getDeporte();
                    String estado = socio.estaHabilitadoParaJugar(deporte) ? "HABILITADO" : "NO HABILITADO";
                    return deporte.getNombre() + " (" + c.getEquipo().getNombre() + "): " + estado
                            + "\n   " + c.consultarEstado();
                }))
                .ejecutarAlMostrar();
    }

    private PanelFormulario estadisticas() {
        return new PanelFormulario("Mis estadísticas", null, "Actualizar", f -> {
            StringBuilder sb = new StringBuilder();
            for (DeporteConjunto d : club.getDeportes()) {
                List<EstadisticaPartido> lista = socio.consultarEstadisticasPorDeporte(d);
                sb.append(d.getNombre()).append(": ").append(lista.size()).append(" partido(s)\n");
                for (EstadisticaPartido e : lista) {
                    sb.append("   - ").append(describir(e)).append('\n');
                }
            }
            return sb.toString();
        }).ejecutarAlMostrar();
    }

    private static String describir(EstadisticaPartido e) {
        if (e instanceof EstadisticaFutbol) {
            EstadisticaFutbol f = (EstadisticaFutbol) e;
            return "goles " + f.getGoles() + ", asistencias " + f.getAsistencias()
                    + ", amarillas " + f.getTarjetasAmarillas() + (f.isTarjetasRojas() ? ", ROJA" : "");
        }
        if (e instanceof EstadisticaBaloncesto) {
            EstadisticaBaloncesto b = (EstadisticaBaloncesto) e;
            return "puntos " + b.getPuntos() + ", rebotes " + b.getRebotes();
        }
        if (e instanceof EstadisticaVoleibol) {
            EstadisticaVoleibol v = (EstadisticaVoleibol) e;
            return "aces " + v.getAces() + ", bloqueos " + v.getBloques();
        }
        return e.toString();
    }

    private PanelFormulario puntos() {
        return new PanelFormulario("Mis puntos de fidelidad", null, "Actualizar",
                f -> "Tienes " + socio.getPuntosFidelidad() + " puntos.")
                .ejecutarAlMostrar();
    }
}