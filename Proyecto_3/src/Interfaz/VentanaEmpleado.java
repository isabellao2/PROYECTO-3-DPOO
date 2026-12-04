package Interfaz;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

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
import Paneles.PanelCompraTienda;
import Paneles.PanelFormulario;
import Paneles.PanelesComunes;

// las opciones de turnos, sugerencias, tienda y torneos,el entrenador y el fisioterapeuta suman las suyas, igual que en el menú de consola.
public class VentanaEmpleado extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Empleado empleado;

    public VentanaEmpleado(SesionClub sesion, Empleado empleado) {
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
                f -> Descripcion.lista(empleado.getTurnos(), "No tienes turnos asignados.", Descripcion::turno))
                .ejecutarAlMostrar();
    }

    private PanelFormulario cambioDeTurno() {
        return new PanelFormulario("Solicitar un cambio de turno",
                "La solicitud queda pendiente hasta que el administrador la apruebe o la rechace.", "Solicitar", f -> {
                    Turno actual = f.leerOpcion("turno", Turno.class);
                    DayOfWeek dia = f.leerOpcion("dia", DayOfWeek.class);
                    LocalTime hora = f.leerHora("hora");
                    empleado.solicitarCambioTurno(actual, new Turno(empleado, dia, hora));
                    return "Solicitud enviada. Queda pendiente hasta que el administrador la gestione.";
                })
                .agregarCombo("turno", "Turno a cambiar", () -> Opciones.de(empleado.getTurnos(), Descripcion::turno))
                .agregarCombo("dia", "Nuevo día", () -> Opciones.de(Arrays.asList(DayOfWeek.values()), VentanaEmpleado::nombreDia))
                .agregarTexto("hora", "Nueva hora (HH:MM)");
    }

    private static String nombreDia(DayOfWeek dia) {
        return dia.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));
    }

    private PanelFormulario sugerir() {
        return new PanelFormulario("Sugerir un producto nuevo",
                "El administrador revisa la sugerencia antes de agregarla.", "Sugerir", f -> {
                    String nombre = f.leerTexto("nombre");
                    double precio = f.leerDecimal("precio");
                    boolean esBebida = f.leerCasilla("bebida");
                    boolean caliente = esBebida && f.leerCasilla("caliente");
                    List<String> alergenos = new ArrayList<>();
                    String texto = f.leerTextoOpcional("alergenos");
                    if (!esBebida && texto != null && !texto.equalsIgnoreCase("NINGUNO")) {
                        for (String a : texto.split(",")) {
                            if (!a.isBlank()) {
                                alergenos.add(a.trim());
                            }
                        }
                    }
                    empleado.sugerirProducto(nombre, precio, esBebida, caliente, alergenos);
                    return "Sugerencia registrada: " + nombre + ". Queda pendiente de aprobación.";
                })
                .agregarTexto("nombre", "Nombre del producto")
                .agregarTexto("precio", "Precio")
                .agregarCasilla("bebida", "¿Es una bebida? (sin marcar = snack)")
                .agregarCasilla("caliente", "¿Es caliente? (solo bebidas)")
                .agregarTexto("alergenos", "Alérgenos separados por coma (solo snacks)");
    }

    private PanelFormulario verSugerencias() {
        return new PanelFormulario("Mis sugerencias", null, "Actualizar",
                f -> Descripcion.lista(empleado.getSugerencias(), "Aún no has hecho sugerencias.",
                        s -> s.getNombre() + " | $" + (long) s.getPrecio() + " | "
                                + (s.esBebida() ? "bebida" : "snack") + " | " + s.getEstado()))
                .ejecutarAlMostrar();
    }
}

