package Interfaz;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import Entrenamiento.Asistencia;
import Entrenamiento.SesionesEntrenamiento;
import Partidos.EstadisticaBaloncesto;
import Partidos.EstadisticaFutbol;
import Partidos.EstadisticaPartido;
import Partidos.EstadisticaVoleibol;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.Venta;
import Torneos.Torneo;
import Usuarios.Socio;
import Usuarios.Turno;
import DeporteConjunto.Equipo;
import DeporteIndividual.Reserva;
import Partidos.Partido;
import Partidos.PartidoCompetencia;
import Partidos.PartidoInterno;

// solo transofrma datos del proyecto a texto o formato util para la interfaz
public final class Descripcion {

    private Descripcion() {
    }

    //evalua elementos o colecciones considerando elementos vacios 
    public static <T> String lista(Collection<T> elementos, String vacio, Function<T, String> texto) {
        if (elementos.isEmpty()) {
            return vacio;
        }
        StringBuilder sb = new StringBuilder();
        for (T e : elementos) {
            sb.append(texto.apply(e)).append('\n');
        }
        return sb.toString();
    }
    // toma la info de todas las cosas de un torneo y las vuelve un string util para la interfaz 
    public static String torneo(Torneo t) {
        return t.getNombre() + " | " + t.getTipo() + " | " + t.getModalidad() + " | " + t.getDeporte() + " "
                + t.getCategoria() + " | " + t.getFecha() + " | " + t.getEstado() + " | inscritos: "
                + t.getInscripciones().size() + "/" + t.getCupos() + " | tarifa: $" + (long) t.getTarifa();
    }
 // toma la info de todas las cosas de un articulo y las vuelve un string util para la interfaz 
    public static String articulo(Articulo a) {
        return a.getNombre() + " | $" + (long) a.getPrecio() + " | disponibles: " + a.getCantidadDisponible()
                + " | " + a.getUbicacion();
    }
 // toma la info de todas las cosas de una venta y las vuelve un string util para la interfaz 
    public static String venta(Venta v) {
        return v.getFecha() + " | " + v.getRubro() + " | $" + (long) v.calcularTotal();
    }
 // toma la info de todas las cosas de un turno y las vuelve un string util para la interfaz 
    public static String turno(Turno t) {
        String texto = t.getDia() + " " + t.getHora();
        if (t.estaPendiente() && t.getTurnoNuevo() != null) {
            texto += " (cambio pendiente a " + t.getTurnoNuevo().getDia() + " " + t.getTurnoNuevo().getHora() + ")";
        } else if (t.getEstado() != null) {
            texto += " (última solicitud: " + t.getEstado() + ")";
        }
        return texto;
    }
 // toma la info de todas las cosas de una sesion y las vuelve un string util para la interfaz 
    public static String sesion(SesionesEntrenamiento s) {
        return s.getInicio() + " a " + s.getFin() + " | " + s.getInstalacion().getNombre()
                + " | convocados: " + s.getJugConvocados().size();
    }
 // toma la info de todas las cosas de la asistencia y las vuelve un string util para la interfaz 
    public static String sesionConAsistencias(SesionesEntrenamiento s) {
        StringBuilder sb = new StringBuilder(sesion(s)).append('\n');
        for (Socio j : s.getJugConvocados()) {
            Asistencia a = s.getAsistencia(j);
            String estado = "sin registrar";
            if (a != null) {
                estado = a.getEstado();
                if (a.tieneEvaluacion()) {
                    estado += ", nota " + a.getNota() + " (" + a.getComentario() + ")";
                }
            }
            sb.append("   - ").append(j.getLogin()).append(": ").append(estado).append('\n');
        }
        return sb.toString();
    }
        
    // toma la info de un partido y la vuelve un string util para la interfaz
    public static String partido(Partido p) {
        String fecha = new SimpleDateFormat("yyyy-MM-dd").format(p.getFecha());
        String marcador = p.getMarcadorLocal() + " - " + p.getMarcadorVisitante();
        String encuentro;
        if (p instanceof PartidoInterno && ((PartidoInterno) p).getEquiposParticipantes().size() >= 2) {
            List<Equipo> eq = ((PartidoInterno) p).getEquiposParticipantes();
            encuentro = eq.get(0).getNombre() + "  " + marcador + "  " + eq.get(1).getNombre() + " (interno)";
        } else if (p instanceof PartidoCompetencia) {
            PartidoCompetencia pc = (PartidoCompetencia) p;
            encuentro = pc.getEquipoClub().getNombre() + "  " + pc.golesClub() + " - " + pc.golesRival() + "  "
                    + pc.getEquipoExterno().getNombre() + " (" + pc.getCompetencia().getNombre() + ")";
        } else {
            encuentro = marcador;
        }
        return fecha + " | " + p.getDeporte().getNombre() + " | " + encuentro
                + " | jugadores: " + p.getParticipantes().size();
    }

    // toma la info de una reserva y la vuelve un string util para la interfaz
    public static String reserva(Reserva r) {
        return r.getInicio() + " a " + r.getFin().toLocalTime() + " | " + r.getInstalacion().getNombre()
                + " | " + (r.getSocio() == null ? "-" : r.getSocio().getLogin())
                + " | " + r.getModalidad() + ", " + r.getNumeroJugadores() + " jugadores";
    }

    public static String pesos(double valor) {
    return "$" + java.text.NumberFormat.getIntegerInstance(java.util.Locale.forLanguageTag("es-CO"))
            .format(Math.round(valor));
}
}
