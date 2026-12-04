package Interfaz;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import Graficas.PanelGraficas;
import Paneles.PanelFormulario;
import Paneles.PanelesComunes;
import Torneos.EncuentroTorneo;
import Torneos.InscripcionTorneo;
import Torneos.Modalidad;
import Torneos.Torneo;
import Torneos.TipoTorneo;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.Venta;
import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.Socio;
import Usuarios.SugerenciaProducto;
import Usuarios.Turno;
import club.Club;

// diseno con un panel por accion
public class VentanaAdministrador extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Administrador admin;

    public VentanaAdministrador(SesionClub sesion, Administrador admin) {
        super(sesion, admin, "Administrador");
        this.club = sesion.getClub();
        this.admin = admin;

        agregarOpcion("Crear jugador", crearJugador());
        agregarOpcion("Dar de baja a un jugador", bajaJugador());
        agregarOpcion("Crear equipo", crearEquipo());
        agregarOpcion("Dar de baja un equipo", bajaEquipo());
        agregarOpcion("Inventario por ubicación", inventario());
        agregarOpcion("Productos agotados", agotados());
        agregarOpcion("Reabastecer un artículo", reabastecer());
        agregarOpcion("Cambios de turno", cambiosDeTurno());
        agregarOpcion("Reporte de ventas", reporteVentas());
        agregarOpcion("Historial de reservas", historial("Historial de reservas",
                () -> Descripcion.lista(admin.consultarHistorialReservas(), "No hay reservas.", Object::toString)));
        agregarOpcion("Historial de partidos", historial("Historial de partidos",
                () -> Descripcion.lista(admin.consultarHistorialPartidos(), "No hay partidos.", Object::toString)));
        agregarOpcion("Historial de entrenamientos", historial("Historial de entrenamientos",
                () -> Descripcion.lista(admin.consultarHistorialEntrenamiento(), "No hay sesiones.",
                        Descripcion::sesionConAsistencias)));
        agregarOpcion("Crear torneo", crearTorneo());
        agregarOpcion("Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Inscribir un equipo en un torneo", inscribirEquipo());
        agregarOpcion("Iniciar un torneo", iniciarTorneo());
        agregarOpcion("Programar encuentro", programarEncuentro());
        agregarOpcion("Registrar resultado de encuentro", registrarResultado());
        agregarOpcion("Finalizar un torneo", finalizarTorneo());
        agregarOpcion("Historial de un torneo", historialTorneo());
        agregarOpcion("Revisar sugerencias de productos", sugerencias());
        agregarOpcion("Gráficas", new PanelGraficas(club));
        abrir();
    }   

    private PanelFormulario historial(String titulo, java.util.function.Supplier<String> texto) {
        return new PanelFormulario(titulo, null, "Actualizar", f -> texto.get()).ejecutarAlMostrar();
    }
}

