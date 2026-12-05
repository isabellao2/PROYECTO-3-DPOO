package Interfaz;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import DeporteConjunto.Categoria;
import DeporteConjunto.DeporteConjunto;
import DeporteConjunto.Equipo;
import DeporteIndividual.DisciplinaIndividual;
import DeporteIndividual.Instalacion;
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
import Paneles.PanelTabla;
import Paneles.PanelSugerencias;
import TiendaCafeteria.Bebida;
import TiendaCafeteria.Snack;
import Graficas.GraficaRendimiento;
import Usuarios.Estudiante;
import Usuarios.PersonaExterna;
import Usuarios.Usuario;
import java.awt.GridLayout;
import javax.swing.JPanel;
import Competencias.Competencia;
import Competencias.EquipoExterno;
import Competencias.FilaPosicion;
import Competencias.InscripcionCompetencia;
import DeporteConjunto.ComposicionEquipo;


// diseno con un panel por accion
public class VentanaAdministrador extends VentanaPrincipal {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Administrador admin;

    public VentanaAdministrador(SesionClub sesion, Administrador admin) {
        super(sesion, admin, "Administrador");
        this.club = sesion.getClub();
        this.admin = admin;

        agregarOpcion("Jugadores y equipos", "Crear jugador", crearJugador());
        agregarOpcion("Jugadores y equipos", "Dar de baja a un jugador", bajaJugador());
        agregarOpcion("Jugadores y equipos", "Crear equipo", crearEquipo());
        agregarOpcion("Jugadores y equipos", "Dar de baja un equipo", bajaEquipo());
        agregarOpcion("Jugadores y equipos", "Registrar estudiante o persona externa", registrarParticipanteExterno());
        agregarOpcion("Tienda y cafetería", "Inventario por ubicación", inventario());
        agregarOpcion("Tienda y cafetería", "Productos agotados", agotados());
        agregarOpcion("Tienda y cafetería", "Reabastecer un artículo", reabastecer());
        agregarOpcion("Tienda y cafetería", "Menú de la cafetería", menuCafeteria());
        agregarOpcion("Tienda y cafetería", "Revisar sugerencias de productos", new PanelSugerencias(admin));
        agregarOpcion("Tienda y cafetería", "Trasladar un artículo", trasladarArticulo());   
        agregarOpcion("Personal", "Cambios de turno", cambiosDeTurno());
        agregarOpcion("Instalaciones", "Inventario de instalaciones", inventarioInstalaciones()); 
        agregarOpcion("Reportes", "Reporte de ventas", reporteVentas());
        agregarOpcion("Reportes", "Registrar pago de mensualidad", registrarMensualidad());   
        agregarOpcion("Reportes", "Historial de reservas", historial("Historial de reservas",
                () -> Descripcion.lista(admin.consultarHistorialReservas(), "No hay reservas.", Descripcion::reserva)));
        agregarOpcion("Reportes", "Historial de partidos", historial("Historial de partidos",
                () -> Descripcion.lista(admin.consultarHistorialPartidos(), "No hay partidos.", Descripcion::partido)));
        agregarOpcion("Reportes", "Historial de entrenamientos", historial("Historial de entrenamientos",
                () -> Descripcion.lista(admin.consultarHistorialEntrenamiento(), "No hay sesiones.",
                        Descripcion::sesionConAsistencias)));
        agregarOpcion("Torneos", "Ver torneos", PanelesComunes.verTorneos(club));
        agregarOpcion("Torneos", "Crear torneo", crearTorneo());
        agregarOpcion("Torneos", "Inscribir un equipo en un torneo", inscribirEquipo());
        agregarOpcion("Torneos", "Retirar un equipo de un torneo", retirarEquipo());
        agregarOpcion("Torneos", "Iniciar un torneo", iniciarTorneo());
        agregarOpcion("Torneos", "Programar encuentro", programarEncuentro());
        agregarOpcion("Torneos", "Registrar resultado de encuentro", registrarResultado());
        agregarOpcion("Torneos", "Finalizar un torneo", finalizarTorneo());
        agregarOpcion("Torneos", "Historial de un torneo", historialTorneo());
        agregarOpcion("Competencias", "Ver competencias", verCompetencias());
        agregarOpcion("Competencias", "Crear competencia", crearCompetencia());
        agregarOpcion("Competencias", "Inscribir equipo con su nómina", inscribirEnCompetencia());
        agregarOpcion("Competencias", "Resultado entre rivales", resultadoEntreRivales());
        agregarOpcion("Competencias", "Tabla de posiciones y goleadores", tablaPosiciones());
        agregarOpcion("Gráficas", "Gráficas", new PanelGraficas(club));
        agregarOpcion("Gráficas", "Asistencia vs. rendimiento",
        new GraficaRendimiento(new Estadisticas.Estadisticas(club)));
        abrir();
    }   

    private PanelFormulario historial(String titulo, java.util.function.Supplier<String> texto) {
        return new PanelFormulario(titulo, null, "Actualizar", f -> texto.get()).ejecutarAlMostrar();
    }
    // Jugadores y equipos 

        /** Tabla con todos los socios del club. Se muestra debajo de crear y dar de baja. */
    private PanelTabla<Socio> registroJugadores() {
        return new PanelTabla<Socio>("Registro de jugadores", club::getSocios)
                .columna("Login", Socio::getLogin)
                .columna("Edad", Socio::getEdad)
                .columna("Equipo", s -> s.getComposicion().isEmpty() ? "Sin equipo"
                        : s.getComposicion().get(0).getEquipo().getNombre())
                .columna("Disciplinas", s -> s.getInscripciones().isEmpty() ? "-"
                        : s.getInscripciones().size() + " inscrita(s)")
                .columna("Puntos", Socio::getPuntosFidelidad)
                .columna("Estado físico", s -> s.isFisicoApto() ? "Apto" : "No apto");
    }

    private PanelFormulario crearJugador() {
        PanelTabla<Socio> registro = registroJugadores();
        return new PanelFormulario("Crear jugador", "Registra un socio nuevo con su login y contraseña.", "Crear", f -> {
            Socio nuevo = admin.crearJugador(f.leerTexto("login"), f.leerTexto("clave"), f.leerEntero("edad"));
            registro.marcar(nuevo);
            return "El jugador " + nuevo.getLogin() + " fue creado correctamente\n"
                    + "Ya aparece en el registro y puede iniciar sesión con la contraseña que le asignaste.";
        })
                .agregarTexto("login", "Login")
                .agregarClave("clave", "Contraseña")
                .agregarTexto("edad", "Edad")
                .conRegistro(registro);
    }

    private PanelFormulario bajaJugador() {
        return new PanelFormulario("Dar de baja a un jugador",
                "Escribe el login o elígelo de la lista.", "Dar de baja", f -> {
                    Socio socio = f.leerOpcion("socio", Socio.class);
                    if (!socio.getHistorialCompras().isEmpty()) {
                        throw new IllegalArgumentException("No se puede dar de baja a " + socio.getLogin()
                                + ": tiene compras registradas y quedarían sin comprador.");
                    }
                    if (!ventanaAvisos.confirmar(f, "¿Seguro que quieres dar de baja a " + socio.getLogin() + "?")) {
                        return "No se dio de baja a " + socio.getLogin() + "\nCancelaste la operación.";
                    }
                    admin.darDeBajaJugador(socio);
                    return "El jugador " + socio.getLogin() + " fue dado de baja\n"
                            + "Ya no aparece en el registro ni puede iniciar sesión.";
                })
                .agregarComboBuscable("socio", "Jugador",
                        () -> Opciones.de(club.getSocios(), s -> s.getLogin() + " (" + s.getEdad() + " años)"))
                .conRegistro(registroJugadores());
    }

        // Tabla con todos los equipos del club. Se muestra primero  crear y dar de baja.
    private PanelTabla<Equipo> registroEquipos() {
        return new PanelTabla<Equipo>("Registro de equipos", club::getEquipos)
                .columna("Equipo", Equipo::getNombre)
                .columna("Deporte", e -> e.getDeporte().getNombre())
                .columna("Categoría", e -> e.getCategoria().getNombre())
                .columna("Jugadores", e -> e.getComposicion().size() + " / " + e.getCupoMaximo())
                .columna("Habilitados", Equipo::contarHabilitados)
                .columna("Puede jugar", e -> e.cumpleMinimoJugadores() ? "Sí"
                        : "No (mínimo " + e.getDeporte().getNumeroMinimoJugadores() + ")");
    }

    private PanelFormulario crearEquipo() {
        PanelTabla<Equipo> registro = registroEquipos();
        return new PanelFormulario("Crear equipo", "El cupo debe ser al menos el mínimo de jugadores del deporte.",
                "Crear", f -> {
                    Equipo nuevo = admin.crearEquipo(f.leerTexto("nombre"), f.leerOpcion("deporte", DeporteConjunto.class),
                            f.leerOpcion("categoria", Categoria.class), f.leerEntero("cupo"));
                    registro.marcar(nuevo);
                    return "El equipo " + nuevo.getNombre() + " fue creado correctamente\n"
                            + nuevo.getDeporte().getNombre() + " · " + nuevo.getCategoria().getNombre()
                            + " · cupo de " + nuevo.getCupoMaximo() + " jugadores. Ya aparece en el registro.";
                })
                .agregarTexto("nombre", "Nombre del equipo")
                .agregarCombo("deporte", "Deporte", () -> Opciones.de(club.getDeportes(),
                        d -> d.getNombre() + " (mínimo " + d.getNumeroMinimoJugadores() + " jugadores)"))
                .agregarCombo("categoria", "Categoría", () -> Opciones.de(club.getCategorias(),
                        c -> c.getNombre() + " (" + c.getEdadMinima() + " a " + c.getEdadMaxima() + " años)"))
                .agregarTexto("cupo", "Cupo máximo")
                .conRegistro(registro);
    }

    private PanelFormulario bajaEquipo() {
        return new PanelFormulario("Dar de baja un equipo", "Escribe el nombre o elígelo de la lista.", "Dar de baja", f -> {
            Equipo equipo = f.leerOpcion("equipo", Equipo.class);
            if (!ventanaAvisos.confirmar(f, "¿Seguro que quieres dar de baja a " + equipo.getNombre() + "?")) {
                return "No se dio de baja a " + equipo.getNombre() + "\nCancelaste la operación.";
            }
            int jugadores = equipo.getComposicion().size();
            admin.darDeBajaEquipo(equipo);
            return "El equipo " + equipo.getNombre() + " fue dado de baja\n"
                    + jugadores + " jugadores quedaron sin equipo en " + equipo.getDeporte().getNombre() + ".";
        })
                .agregarComboBuscable("equipo", "Equipo", () -> Opciones.de(club.getEquipos(),
                        e -> e.getNombre() + " (" + e.getDeporte().getNombre() + ", " + e.getCategoria().getNombre() + ")"))
                .conRegistro(registroEquipos());
    }


    // Tienda sugerencias y reabastecimietno
  

    private PanelFormulario reabastecer() {
        return new PanelFormulario("Reabastecer un artículo", null, "Reabastecer", f -> {
            Articulo articulo = f.leerOpcion("articulo", Articulo.class);
            admin.restablecerArticulo(articulo, null, f.leerEntero("cantidad"));
            return "Ahora hay " + articulo.getCantidadDisponible() + " de " + articulo.getNombre()
                    + " en " + articulo.getUbicacion() + ".";
        })
                .agregarCombo("articulo", "Artículo", () -> Opciones.de(admin.consultarInventario(),
                        a -> a.getNombre() + " | " + a.getUbicacion() + " | disponibles: " + a.getCantidadDisponible()))
                .agregarTexto("cantidad", "Cantidad a agregar");
    }

    private PanelFormulario sugerencias() {
        return new PanelFormulario("Revisar sugerencias de productos",
                "Si la apruebas, el producto se agrega a la cafetería.", "Guardar decisión", f -> {
                    SugerenciaProducto s = f.leerOpcion("sugerencia", SugerenciaProducto.class);
                    boolean aprobar = "APROBAR".equals(f.leerOpcion("decision", String.class));
                    admin.gestionarSugerencia(s, aprobar);
                    return aprobar ? "Aprobada: " + s.getNombre() + " ya está en la cafetería."
                                   : "Sugerencia rechazada: " + s.getNombre();
                })
                .agregarCombo("sugerencia", "Sugerencia", () -> Opciones.de(admin.consultarSugerenciasPendientes(),
                        s -> s.getNombre() + " | $" + (long) s.getPrecio() + " | de " + s.getEmpleado().getLogin()))
                .agregarCombo("decision", "Decisión", () -> Opciones.textos("APROBAR", "RECHAZAR"));
    }

    private PanelTabla<Articulo> inventario() {
    return new PanelTabla<Articulo>("Inventario por ubicación", admin::consultarInventario)
            .columna("Artículo", Articulo::getNombre)
            .columna("Categoría", Articulo::getCategoria)
            .columna("Ubicación", Articulo::getUbicacion)
            .columna("Precio", a -> Descripcion.pesos(a.getPrecio()))
            .columna("Cantidad", Articulo::getCantidadDisponible)
            .columna("Estado", a -> a.getCantidadDisponible() == 0 ? "Agotado"
                    : a.getCantidadDisponible() <= 3 ? "Pocas unidades" : "Disponible")
            .comoPagina("Todos los artículos de la tienda con su precio y cantidad disponible.");
}

// Solo los artículos con cantidad 0. pues es para reabastecer 
private PanelTabla<Articulo> agotados() {
    return new PanelTabla<Articulo>("Productos agotados", () -> {
        List<Articulo> sinExistencias = new ArrayList<>();
        for (Articulo a : admin.consultarInventario()) {
            if (a.getCantidadDisponible() == 0) {
                sinExistencias.add(a);
            }
        }
        return sinExistencias;
    })
            .columna("Artículo", Articulo::getNombre)
            .columna("Ubicación", Articulo::getUbicacion)
            .columna("Precio", a -> Descripcion.pesos(a.getPrecio()))
            .columna("Cantidad", Articulo::getCantidadDisponible)
            .columna("Agotado en todo el club", a -> admin.consultarProductosAgotados().contains(a.getNombre())
                    ? "Sí" : "No, hay en otra ubicación")
            .comoPagina("Artículos sin existencias. Repónlos en \"Reabastecer un artículo\".");
}

// bebidas y snacks en una sola tabla.
private PanelTabla<Object> menuCafeteria() {
    return new PanelTabla<Object>("Menú de la cafetería", () -> {
        List<Object> productos = new ArrayList<>(club.getCafeteria().getBebidas());
        productos.addAll(club.getCafeteria().getSnacks());
        return productos;
    })
            .columna("Producto", p -> p instanceof Bebida ? ((Bebida) p).getNombre() : ((Snack) p).getNombre())
            .columna("Tipo", p -> p instanceof Bebida ? (((Bebida) p).isCaliente() ? "Bebida caliente" : "Bebida fría")
                    : "Snack")
            .columna("Precio", p -> Descripcion.pesos(p instanceof Bebida ? ((Bebida) p).getPrecio() : ((Snack) p).getPrecio()))
            .columna("Alérgenos", p -> p instanceof Snack && ((Snack) p).tieneAlergenos()
                    ? String.join(", ", ((Snack) p).getAlergenos()) : "-")
            .comoPagina("Bebidas y snacks que se venden hoy. Los productos nuevos llegan por las sugerencias aprobadas.");
}


    // Personal y reportes


    private PanelFormulario cambiosDeTurno() {
        return new PanelFormulario("Cambios de turno", "Solicitudes pendientes de los empleados.", "Guardar decisión", f -> {
            Turno turno = f.leerOpcion("solicitud", Turno.class);
            boolean aprobar = "APROBAR".equals(f.leerOpcion("decision", String.class));
            admin.gestionarCambioTurno(turno.getEmpleado(), turno, aprobar);
            return aprobar ? "Cambio aprobado." : "Cambio rechazado.";
        })
                .agregarCombo("solicitud", "Solicitud", () -> {
                    List<Turno> pendientes = new ArrayList<>();
                    for (Empleado e : club.getEmpleados()) {
                        for (Turno t : e.getTurnos()) {
                            if (t.estaPendiente()) {
                                pendientes.add(t);
                            }
                        }
                    }
                    return Opciones.de(pendientes, t -> t.getEmpleado().getLogin() + " | " + Descripcion.turno(t));
                })
                .agregarCombo("decision", "Decisión", () -> Opciones.textos("APROBAR", "RECHAZAR"));
    }

    private PanelFormulario reporteVentas() {
        return new PanelFormulario("Reporte de ventas", "El periodo se calcula alrededor de la fecha de referencia.",
                "Consultar", f -> {
                    String rubro = f.leerOpcion("rubro", String.class);
                    Administrador.Periodo periodo = f.leerOpcion("periodo", Administrador.Periodo.class);
                    List<Venta> ventas = admin.reporteVentas(rubro, periodo, f.leerFecha("fecha"));
                    return "--- Ventas de " + rubro + " (" + periodo + ") ---\n"
                            + Descripcion.lista(ventas, "  (ninguna)\n", v -> "  " + v.getFecha() + " | "
                                    + v.getComprador().getLogin() + " | subtotal $" + (long) v.getValor()
                                    + " | total $" + (long) v.calcularTotal())
                            + "\nTotal vendido: $" + (long) Administrador.sumarTotales(ventas);
                })
                .agregarCombo("rubro", "Rubro", () -> Opciones.textos(Administrador.RUBRO_TIENDA,
                        Administrador.RUBRO_CAFETERIA, Administrador.RUBRO_MENSUALIDAD))
                .agregarCombo("periodo", "Periodo", () -> Opciones.de(java.util.Arrays.asList(Administrador.Periodo.values()),
                        Enum::name))
                .agregarTexto("fecha", "Fecha de referencia (AAAA-MM-DD)");
    }

    // =================================================================
    // Torneos
    // =================================================================

    /** Lista de torneos para los combos. */
    private List<Opciones> torneos() {
        return Opciones.de(admin.consultarTorneos(), t -> t.getNombre() + " (" + t.getEstado() + ")");
    }

    private PanelFormulario crearTorneo() {
        PanelFormulario formulario = new PanelFormulario("Crear torneo",
                "Recreativo: gratis, premio en bono. Competitivo: con tarifa, premio en efectivo.", "Crear", f -> {
                    TipoTorneo tipo = f.leerOpcion("tipo", TipoTorneo.class);
                    double tarifa = tipo == TipoTorneo.competitivo ? f.leerDecimal("tarifa") : 0;
                    double bono = tipo == TipoTorneo.recreativo ? f.leerDecimal("bono") : 0;
                    Torneo t = admin.crearTorneo(f.leerTexto("nombre"), tipo, f.leerOpcion("modalidad", Modalidad.class),
                            f.leerOpcion("deporte", String.class), f.leerOpcion("categoria", String.class),
                            f.leerEntero("cupos"), tarifa, f.leerFecha("fecha"), bono);
                    return "Torneo creado: " + t.getNombre() + ". Cupos preferenciales (20%): " + t.getCuposPreferenciales();
                });
        formulario.agregarTexto("nombre", "Nombre del torneo")
                .agregarCombo("tipo", "Tipo", () -> Opciones.de(java.util.Arrays.asList(TipoTorneo.values()), Enum::name))
                .agregarCombo("modalidad", "Modalidad", () -> Opciones.de(java.util.Arrays.asList(Modalidad.values()), Enum::name))
                .agregarCombo("deporte", "Deporte o disciplina", () -> {
                    List<Opciones> lista = new ArrayList<>();
                    if (formulario.valorElegido("modalidad", Modalidad.class) == Modalidad.CONJUNTO) {
                        club.getDeportes().forEach(d -> lista.add(new Opciones(d.getNombre(), d.getNombre())));
                    } else {
                        club.getDisciplinas().forEach(d -> lista.add(new Opciones(d.getNombre(), d.getNombre())));
                    }
                    return lista;
                })
                .agregarCombo("categoria", "Categoría o nivel", () -> {
                    if (formulario.valorElegido("modalidad", Modalidad.class) == Modalidad.CONJUNTO) {
                        List<Opciones> lista = new ArrayList<>();
                        club.getCategorias().forEach(c -> lista.add(new Opciones(c.getNombre(), c.getNombre())));
                        return lista;
                    }
                    return Opciones.textos("Principiante", "Intermedio", "Avanzado");
                })
                .agregarTexto("cupos", "Número de cupos")
                .agregarTexto("tarifa", "Tarifa (solo competitivo)")
                .agregarTexto("bono", "Valor del bono (solo recreativo)")
                .agregarTexto("fecha", "Fecha (AAAA-MM-DD)")
                .alCambiar("modalidad", "deporte", "categoria");
        return formulario;
    }

    private PanelFormulario inscribirEquipo() {
        return new PanelFormulario("Inscribir un equipo en un torneo", "Solo para torneos de modalidad CONJUNTO.",
                "Inscribir", f -> {
                    Torneo torneo = f.leerOpcion("torneo", Torneo.class);
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    torneo.liberarSiCorresponde(LocalDate.now());
                    torneo.inscripcionEquipos(equipo, false);
                    return equipo.getNombre() + " quedó inscrito en " + torneo.getNombre() + ".";
                })
                .agregarCombo("torneo", "Torneo", this::torneos)
                .agregarCombo("equipo", "Equipo", () -> Opciones.de(club.getEquipos(), Equipo::getNombre));
    }

    private PanelFormulario iniciarTorneo() {
        return new PanelFormulario("Iniciar un torneo", "Al iniciarlo ya no admite inscripciones ni retiros.",
                "Iniciar", f -> {
                    Torneo torneo = f.leerOpcion("torneo", Torneo.class);
                    admin.iniciarTorneo(torneo);
                    return "Torneo iniciado: " + torneo.getNombre();
                }).agregarCombo("torneo", "Torneo", this::torneos);
    }

    private PanelFormulario programarEncuentro() {
        PanelFormulario formulario = new PanelFormulario("Programar encuentro", "Elige dos inscritos del mismo torneo.",
                "Programar", f -> {
                    Torneo torneo = f.leerOpcion("torneo", Torneo.class);
                    EncuentroTorneo e = torneo.programarEncuentro(f.leerOpcion("uno", InscripcionTorneo.class),
                            f.leerOpcion("dos", InscripcionTorneo.class));
                    return "Encuentro #" + e.getNumero() + " programado: " + e;
                });
        formulario.agregarCombo("torneo", "Torneo", this::torneos)
                .agregarCombo("uno", "Participante 1", () -> inscritos(formulario.valorElegido("torneo", Torneo.class)))
                .agregarCombo("dos", "Participante 2", () -> inscritos(formulario.valorElegido("torneo", Torneo.class)))
                .alCambiar("torneo", "uno", "dos");
        return formulario;
    }

    private PanelFormulario registrarResultado() {
        PanelFormulario formulario = new PanelFormulario("Registrar resultado de encuentro", null, "Registrar", f -> {
            Torneo torneo = f.leerOpcion("torneo", Torneo.class);
            EncuentroTorneo e = f.leerOpcion("encuentro", EncuentroTorneo.class);
            torneo.registrarResultado(e.getNumero(), f.leerEntero("puntos1"), f.leerEntero("puntos2"));
            return "Resultado registrado: " + e;
        });
        formulario.agregarCombo("torneo", "Torneo", this::torneos)
                .agregarCombo("encuentro", "Encuentro", () -> {
                    Torneo t = formulario.valorElegido("torneo", Torneo.class);
                    List<EncuentroTorneo> pendientes = new ArrayList<>();
                    if (t != null) {
                        for (EncuentroTorneo e : t.getEncuentros()) {
                            if (!e.isJugado()) {
                                pendientes.add(e);
                            }
                        }
                    }
                    return Opciones.de(pendientes, EncuentroTorneo::toString);
                })
                .agregarTexto("puntos1", "Puntos del participante 1")
                .agregarTexto("puntos2", "Puntos del participante 2")
                .alCambiar("torneo", "encuentro");
        return formulario;
    }

    private PanelFormulario finalizarTorneo() {
        PanelFormulario formulario = new PanelFormulario("Finalizar un torneo", null, "Finalizar", f -> {
            Torneo torneo = f.leerOpcion("torneo", Torneo.class);
            InscripcionTorneo ganador = f.leerOpcion("ganador", InscripcionTorneo.class);
            admin.finalizarTorneo(torneo, ganador.getParticipante(), ganador.getEquipo());
            String texto = "Torneo finalizado. Ganador: " + ganador.getNombre();
            if (torneo.getTipo() == TipoTorneo.competitivo) {
                texto += "\nPremio en efectivo: $" + (long) torneo.calcularPremio();
            }
            return texto;
        });
        formulario.agregarCombo("torneo", "Torneo", this::torneos)
                .agregarCombo("ganador", "Ganador", () -> inscritos(formulario.valorElegido("torneo", Torneo.class)))
                .alCambiar("torneo", "ganador");
        return formulario;
    }

    private PanelFormulario historialTorneo() {
        return new PanelFormulario("Historial de un torneo", null, "Ver historial", f -> {
            Torneo t = f.leerOpcion("torneo", Torneo.class);
            StringBuilder sb = new StringBuilder("=== " + t.getNombre() + " (" + t.getEstado() + ") ===\n");
            sb.append("--- Participantes ---\n");
            sb.append(Descripcion.lista(t.getInscripciones(), "  (ninguno)\n", i -> "  " + i.getNombre()
                    + " | cupo " + i.getTipoCupo() + " | pagó $" + (long) i.getTarifaPagada()));
            sb.append("\n--- Encuentros ---\n");
            sb.append(Descripcion.lista(t.getHistorialEncuentros(), "  (ninguno)\n", e -> "  " + e));
            if (t.getGanador() != null) {
                sb.append("\nGanador: ").append(t.getGanador().getLogin());
            } else if (t.getEquipoGanador() != null) {
                sb.append("\nGanador: ").append(t.getEquipoGanador().getNombre());
            }
            return sb.toString();
        }).agregarCombo("torneo", "Torneo", this::torneos);
    }

    // Inscritos de un torneo, para los combos que dependen del torneo elegido
    private List<Opciones> inscritos(Torneo torneo) {
        if (torneo == null) {
            return new ArrayList<>();
        }
        return Opciones.de(torneo.getInscripciones(), InscripcionTorneo::getNombre);
    }

    // P1: mover artículos entre las distintas ubicaciones de inventario" (HU-ADM-01) 
    private PanelFormulario trasladarArticulo() {
        return new PanelFormulario("Trasladar un artículo",
                "Mueve unidades a otra ubicación. Si allá ya existe el artículo se suman; si no, se crea.", "Trasladar", f -> {
                    Articulo origen = f.leerOpcion("articulo", Articulo.class);
                    int cantidad = f.leerEntero("cantidad");
                    Articulo destino = admin.trasladarArticulo(origen, f.leerTexto("destino"), cantidad);
                    return "Se trasladaron " + cantidad + " unidades de " + origen.getNombre() + " a "
                            + destino.getUbicacion() + ". Allá ahora hay " + destino.getCantidadDisponible() + ".";
                })
                .agregarCombo("articulo", "Artículo", () -> Opciones.de(admin.consultarInventario(),
                        a -> a.getNombre() + " | " + a.getUbicacion() + " | disponibles: " + a.getCantidadDisponible()))
                .agregarTexto("destino", "Ubicación destino (ej: Tienda Norte)")
                .agregarTexto("cantidad", "Cantidad a trasladar")
                .conRegistro(inventario());
    }

    //P1: el administrador debe poder ver en detalle el estado del inventario de instalaciones
    private PanelTabla<Instalacion> inventarioInstalaciones() {
        return new PanelTabla<Instalacion>("Inventario de instalaciones", club::getInstalaciones)
                .columna("Instalación", Instalacion::getNombre)
                .columna("Tipo", Instalacion::getTipo)
                .columna("Disciplina", this::disciplinaDe)
                .columna("Capacidad", Instalacion::getCapacidad)
                .columna("Techada", i -> i.isTechada() ? "Sí" : "No")
                .columna("Bebida caliente", i -> i.restringeBebidaCaliente() ? "No permitida" : "Permitida")
                .columna("Ahora", i -> i.estaOcupada(java.time.LocalDateTime.now(),
                        java.time.LocalDateTime.now().plusMinutes(1)) ? "Ocupada" : "Libre")
                .columna("Reservas próximas", i -> {
                    int proximas = 0;
                    for (DeporteIndividual.Reserva r : i.getReservas()) {
                        if (r.getInicio().isAfter(java.time.LocalDateTime.now())) {
                            proximas++;
                        }
                    }
                    return proximas;
                })
                .comoPagina("Canchas y mesas del club con su capacidad y si están ocupadas en este momento.");
    }

    private String disciplinaDe(Instalacion i) {
        for (DisciplinaIndividual d : club.getDisciplinas()) {
            if (d.tieneInstalacion(i)) {
                return d.getNombre();
            }
        }
        return "Deportes de conjunto";
    }

    //P1: los reportes de ventas tienen el rubro "mensualidades"; aquí se registra cada pago. 
    private PanelFormulario registrarMensualidad() {
        return new PanelFormulario("Registrar pago de mensualidad",
                "El pago aparece en el reporte de ventas con el rubro MENSUALIDAD.", "Registrar", f -> {
                    Socio socio = f.leerOpcion("socio", Socio.class);
                    Venta pago = admin.registrarMensualidad(socio, f.leerDecimal("valor"), f.leerFecha("fecha"));
                    return "Mensualidad de " + socio.getLogin() + " registrada por " + Descripcion.pesos(pago.getValor())
                            + " el " + pago.getFecha() + ".";
                })
                .agregarComboBuscable("socio", "Socio", () -> Opciones.de(club.getSocios(), Socio::getLogin))
                .agregarTexto("valor", "Valor (ej: 120000)")
                .agregarTexto("fecha", "Fecha del pago (AAAA-MM-DD)")
                .conRegistro(new PanelTabla<Venta>("Mensualidades registradas", club::getMensualidades)
                        .columna("Fecha", Venta::getFecha)
                        .columna("Socio", v -> v.getComprador().getLogin())
                        .columna("Valor", v -> Descripcion.pesos(v.getValor())));
    }

        /** P2: los equipos pueden "salirse libremente antes de que el torneo inicie" y se libera el cupo. */
    private PanelFormulario retirarEquipo() {
        PanelFormulario formulario = new PanelFormulario("Retirar un equipo de un torneo",
                "Solo antes de que el torneo inicie. El cupo queda libre para otro equipo.", "Retirar", f -> {
                    Torneo torneo = f.leerOpcion("torneo", Torneo.class);
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    torneo.retirarEquipo(equipo);
                    return equipo.getNombre() + " se retiró de " + torneo.getNombre() + ". Cupos ocupados: "
                            + torneo.getInscripciones().size() + " de " + torneo.getCupos() + ".";
                })
                .agregarCombo("torneo", "Torneo", this::torneos);
        formulario.agregarCombo("equipo", "Equipo inscrito", () -> {
            Torneo t = formulario.valorElegido("torneo", Torneo.class);
            List<Equipo> inscritos = new ArrayList<>();
            if (t != null) {
                for (InscripcionTorneo ins : t.getInscripciones()) {
                    if (ins.getEquipo() != null) {
                        inscritos.add(ins.getEquipo());
                    }
                }
            }
            return Opciones.de(inscritos, Equipo::getNombre);
        })
                .alCambiar("torneo", "equipo");
        return formulario;
    }

        
     // P2: estudiantes de la universidad y personas externas pueden participar en los torneos internos.
     //El admin les crea la cuenta (login y contraseña, P1) y después ellos mismos se inscriben y se retiran.
     
    private PanelFormulario registrarParticipanteExterno() {
        PanelTabla<Usuario> registro = new PanelTabla<Usuario>("Estudiantes y personas externas", () -> {
            List<Usuario> externos = new ArrayList<>();
            for (Usuario u : club.getUsuarios()) {
                if (u instanceof Estudiante || u instanceof PersonaExterna) {
                    externos.add(u);
                }
            }
            return externos;
        })
                .columna("Login", Usuario::getLogin)
                .columna("Tipo", u -> u instanceof Estudiante ? "Estudiante" : "Persona externa")
                .columna("Carnet o contacto", u -> u instanceof Estudiante ? ((Estudiante) u).getCarnet()
                        : ((PersonaExterna) u).getContacto());
        return new PanelFormulario("Registrar estudiante o persona externa",
                "Podrán entrar con su login para inscribirse y retirarse de los torneos internos.", "Registrar", f -> {
                    String tipo = f.leerOpcion("tipo", String.class);
                    String login = f.leerTexto("login");
                    String clave = f.leerTexto("clave");
                    String dato = f.leerTexto("dato");
                    Usuario nuevo = tipo.equals("Estudiante") ? admin.crearEstudiante(login, clave, dato)
                            : admin.crearPersonaExterna(login, clave, dato);
                    registro.marcar(nuevo);
                    return tipo + " " + nuevo.getLogin() + " registrado. Ya puede entrar e inscribirse a un torneo.";
                })
                .agregarCombo("tipo", "Tipo", () -> Opciones.textos("Estudiante", "Persona externa"))
                .agregarTexto("login", "Login")
                .agregarTexto("clave", "Contraseña")
                .agregarTexto("dato", "Carnet (estudiante) o correo/teléfono (externo)")
                .conRegistro(registro);
    }

        // Competencias externas (P1: ASCUN y Torneo de los Cerros)

    private PanelTabla<Competencia> registroCompetencias() {
        return new PanelTabla<Competencia>("Competencias registradas", club::getCompetencias)
                .columna("Nombre", Competencia::getNombre)
                .columna("Entidad", Competencia::getEntidad)
                .columna("Temporada", Competencia::getTemporada)
                .columna("Deporte", c -> c.getDeporte().getNombre())
                .columna("Categoría", c -> c.getCategoria().getNombre())
                .columna("Formato", c -> c.esLiga() ? "Liga" : "Grupos y eliminación")
                .columna("Rivales", c -> c.getEquiposParticipantes().size())
                .columna("Equipos del club", VentanaAdministrador::equiposInscritos)
                .columna("Partidos", c -> c.getPartidos().size());
    }

    private static String equiposInscritos(Competencia c) {
        List<String> nombres = new ArrayList<>();
        for (InscripcionCompetencia i : c.getInscripciones()) {
            nombres.add(i.getEquipo().getNombre() + " (" + i.getNomina().size() + ")");
        }
        return nombres.isEmpty() ? "Ninguno" : String.join(", ", nombres);
    }

    private PanelTabla<Competencia> verCompetencias() {
        return registroCompetencias().comoPagina("Circuitos externos en los que participa el club.");
    }

    private PanelFormulario crearCompetencia() {
        PanelTabla<Competencia> registro = registroCompetencias();
        return new PanelFormulario("Crear competencia",
                "Rivales separados por punto y coma, cada uno como Equipo - Institución.", "Crear", f -> {
                    String formato = f.leerOpcion("formato", String.class);
                    Competencia nueva = admin.crearCompetencia(f.leerTexto("nombre"), f.leerTexto("entidad"),
                            f.leerEntero("temporada"), f.leerOpcion("deporte", DeporteConjunto.class),
                            f.leerOpcion("categoria", Categoria.class), formato, f.leerEntero("minimo"),
                            leerRivales(f.leerTexto("rivales")));
                    registro.marcar(nueva);
                    return "Competencia \"" + nueva.getNombre() + "\" creada\n"
                            + nueva.getDeporte().getNombre() + " " + nueva.getCategoria().getNombre() + " · "
                            + nueva.getEquiposParticipantes().size() + " rivales · nómina mínima de "
                            + nueva.getMinimoNomina() + " jugadores.";
                })
                .agregarTexto("nombre", "Nombre")
                .agregarTexto("entidad", "Entidad organizadora")
                .agregarTexto("temporada", "Temporada (año)")
                .agregarCombo("deporte", "Deporte", () -> Opciones.de(club.getDeportes(), DeporteConjunto::getNombre))
                .agregarCombo("categoria", "Categoría", () -> Opciones.de(club.getCategorias(), Categoria::getNombre))
                .agregarCombo("formato", "Formato", () -> java.util.Arrays.asList(
                        new Opciones(Competencia.LIGA, "Liga (todos contra todos)"),
                        new Opciones(Competencia.GRUPOS_Y_ELIMINACION, "Grupos y eliminación directa")))
                .agregarTexto("minimo", "Nómina mínima")
                .agregarTexto("rivales", "Rivales")
                .conRegistro(registro);
    }

    // "Andes FC - Universidad de los Andes; Javeriana - PUJ" -> dos EquipoExterno
    private static List<EquipoExterno> leerRivales(String texto) {
        List<EquipoExterno> rivales = new ArrayList<>();
        for (String parte : texto.split(";")) {
            if (parte.isBlank()) {
                continue;
            }
            String[] datos = parte.split(" - ", 2);
            String equipo = datos[0].trim();
            String institucion = datos.length > 1 ? datos[1].trim() : equipo;
            rivales.add(new EquipoExterno(equipo, institucion));
        }
        return rivales;
    }

    private List<Opciones> competencias() {
        return Opciones.de(club.getCompetencias(), Competencia::toString);
    }

    private PanelFormulario inscribirEnCompetencia() {
        PanelTabla<Competencia> registro = registroCompetencias();
        PanelFormulario formulario = new PanelFormulario("Inscribir equipo con su nómina",
                "Marca los jugadores de la nómina. Solo ellos podrán jugar los partidos oficiales.", "Inscribir", f -> {
                    Competencia competencia = f.leerOpcion("competencia", Competencia.class);
                    Equipo equipo = f.leerOpcion("equipo", Equipo.class);
                    InscripcionCompetencia i = admin.inscribirEnCompetencia(competencia, equipo,
                            f.leerMarcados("nomina", Socio.class));
                    registro.marcar(competencia);
                    return equipo.getNombre() + " quedó inscrito en " + competencia.getNombre() + "\n"
                            + "Nómina de " + i.getNomina().size() + " jugadores.";
                });
        formulario.agregarCombo("competencia", "Competencia", this::competencias)
                .agregarCombo("equipo", "Equipo", () -> {
                    // solo equipos del deporte y la categoría de la competencia
                    Competencia c = formulario.valorElegido("competencia", Competencia.class);
                    List<Equipo> aptos = new ArrayList<>();
                    for (Equipo e : club.getEquipos()) {
                        if (c != null && e.getDeporte().equals(c.getDeporte())
                                && e.getCategoria().getNombre().equals(c.getCategoria().getNombre())) {
                            aptos.add(e);
                        }
                    }
                    return Opciones.de(aptos, Equipo::getNombre);
                })
                .agregarListaMarcable("nomina", "Nómina", () -> {
                    Equipo e = formulario.valorElegido("equipo", Equipo.class);
                    List<Opciones> jugadores = new ArrayList<>();
                    if (e != null) {
                        for (ComposicionEquipo c : e.getComposicion()) {
                            String estado = c.motivoInhabilitacion();
                            jugadores.add(new Opciones(c.getJugador(), c.getJugador().getLogin() + " (#"
                                    + c.getNumeroCamiseta() + ")" + (estado.isEmpty() ? "" : " · " + estado)));
                        }
                    }
                    return jugadores;
                })
                .alCambiar("competencia", "equipo", "nomina")
                .alCambiar("equipo", "nomina");
        return formulario.conRegistro(registro);
    }

    private PanelFormulario resultadoEntreRivales() {
        PanelFormulario formulario = new PanelFormulario("Resultado entre rivales",
                "Partidos entre dos instituciones externas. Cuentan para la tabla de la liga.", "Registrar", f -> {
                    Competencia competencia = f.leerOpcion("competencia", Competencia.class);
                    EquipoExterno local = f.leerOpcion("local", EquipoExterno.class);
                    EquipoExterno visitante = f.leerOpcion("visitante", EquipoExterno.class);
                    int gl = f.leerEntero("goles_local");
                    int gv = f.leerEntero("goles_visitante");
                    admin.registrarResultadoExterno(competencia, local, visitante, gl, gv);
                    return "Resultado registrado\n" + local.getNombre() + " " + gl + " - " + gv + " "
                            + visitante.getNombre() + " en " + competencia.getNombre() + ".";
                });
        formulario.agregarCombo("competencia", "Competencia", this::competencias)
                .agregarCombo("local", "Local", () -> rivalesDe(formulario.valorElegido("competencia", Competencia.class)))
                .agregarCombo("visitante", "Visitante",
                        () -> rivalesDe(formulario.valorElegido("competencia", Competencia.class)))
                .agregarTexto("goles_local", "Marcador local")
                .agregarTexto("goles_visitante", "Marcador visitante")
                .alCambiar("competencia", "local", "visitante");
        return formulario;
    }

    private static List<Opciones> rivalesDe(Competencia c) {
        if (c == null) {
            return new ArrayList<>();
        }
        return Opciones.de(c.getEquiposParticipantes(), e -> e.getNombre() + " (" + e.getClub() + ")");
    }

    private PanelFormulario tablaPosiciones() {
        TablasCompetencia tablas = new TablasCompetencia();
        return new PanelFormulario("Tabla de posiciones y goleadores",
                "Puntos de liga: fútbol 3/1/0, baloncesto 2/1, voleibol 3/0.", "Ver", f -> {
                    Competencia c = f.leerOpcion("competencia", Competencia.class);
                    tablas.mostrar(c);
                    String formato = c.esLiga() ? c.getPartidos().size() + " partidos del club y "
                            + c.getResultadosExternos().size() + " entre rivales"
                            : "Se juega por grupos y eliminación: la tabla de liga no aplica";
                    return c.getNombre() + "\n" + formato + ".";
                })
                .agregarCombo("competencia", "Competencia", this::competencias)
                .conRegistro(tablas);
    }

    /** Las dos tablas de una competencia, una debajo de la otra. */
    private static class TablasCompetencia extends JPanel implements Actualizar {

        private static final long serialVersionUID = 1L;
        private Competencia competencia;
        private final PanelTabla<FilaPosicion> posiciones;
        private final PanelTabla<Map.Entry<Socio, Integer>> goleadores;

        TablasCompetencia() {
            super(new GridLayout(2, 1, 0, 12));
            setOpaque(false);
            posiciones = new PanelTabla<FilaPosicion>("Posiciones",
                    () -> (competencia == null || !competencia.esLiga()) ? new ArrayList<FilaPosicion>()
                            : competencia.tablaPosiciones())
                    .columna("Equipo", FilaPosicion::getEquipo)
                    .columna("PJ", FilaPosicion::getJugados)
                    .columna("G", FilaPosicion::getGanados)
                    .columna("E", FilaPosicion::getEmpatados)
                    .columna("P", FilaPosicion::getPerdidos)
                    .columna("A favor", FilaPosicion::getAFavor)
                    .columna("En contra", FilaPosicion::getEnContra)
                    .columna("Pts", FilaPosicion::getPuntos);
            goleadores = new PanelTabla<Map.Entry<Socio, Integer>>("Goleadores",
                    () -> competencia == null ? new ArrayList<Map.Entry<Socio, Integer>>()
                            : competencia.goleadores().entrySet())
                    .columna("Jugador", e -> e.getKey().getLogin())
                    .columna("Goles / puntos / aces", Map.Entry::getValue)
                    .columna("Partidos", e -> competencia.partidosJugadosPor(e.getKey()));
            add(posiciones);
            add(goleadores);
        }

        void mostrar(Competencia c) {
            this.competencia = c;
        }

        @Override
        public void actualizar() {
            posiciones.actualizar();
            goleadores.actualizar();
        }
    }
}

