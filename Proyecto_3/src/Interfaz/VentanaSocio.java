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

// diesnado con un panel por opcion que puede realizar el socio
public class VentanaSocio extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Socio socio;

    public VentanaSocio(Sesion sesion, Socio socio) {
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
                .agregarCombo("instalacion", "Instalación", () -> Opcion.de(club.getInstalaciones(),
                        i -> i.getNombre() + " (" + i.getTipo() + ", capacidad " + i.getCapacidad() + ")"))
                .agregarTexto("inicio", "Inicio (AAAA-MM-DDTHH:MM)")
                .agregarTexto("fin", "Fin (AAAA-MM-DDTHH:MM)")
                .agregarCombo("modalidad", "Modalidad", () -> Opcion.textos("SENCILLOS", "DOBLES"))
                .agregarTexto("jugadores", "Número de jugadores");
    }

    private PanelFormulario inscribirDisciplina() {
        return new PanelFormulario("Inscribirme a una disciplina individual", null, "Inscribirme", f -> {
            DisciplinaIndividual d = f.leerOpcion("disciplina", DisciplinaIndividual.class);
            socio.inscribirseEnDisciplina(d, f.leerOpcion("nivel", String.class));
            return "Inscripción realizada en " + d.getNombre() + ".";
        })
                .agregarCombo("disciplina", "Disciplina", () -> Opcion.de(club.getDisciplinas(), DisciplinaIndividual::getNombre))

    }}