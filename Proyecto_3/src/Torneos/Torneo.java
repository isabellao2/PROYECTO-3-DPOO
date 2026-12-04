package Torneos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
 
import DeporteConjunto.Equipo;
import Excepciones.ClubException;
import Usuarios.Empleado;
import Usuarios.Turno;
import Usuarios.Usuario;

public class Torneo {
    public static final double porcentaje_premio =0.80;

    private final String nombre;
    private final TipoTorneo tipo;
    private final Modalidad modalidad;
    private final String deporte;
    private final String categoria;
    private final int cupos;
    private final double tarifa;
    private final LocalDate fecha;
       private final double valorBono;
    private final List <InscripcionTorneo> inscripciones;
    private EstadoTorneo estado;
    private boolean preferencialLiberados;
    private final List<String> historialEncuentros = new ArrayList<>();
    private final List<EncuentroTorneo> encuentros = new ArrayList<>();
    private final List<PremiosTorneo> premios = new ArrayList<>();
    private Usuario ganador;
    private Equipo equipoGanador;

    // constructor con los casos de valores nulos o vacios

    public Torneo(String nombre, TipoTorneo tipo, Modalidad modalidad, String deporte, String categoria, int cupos, double tarifa, LocalDate fecha, double valorBono) throws ClubException {
                if (nombre == null || nombre.isBlank ()){
                    throw new ClubException ("El torneo debe tener un nombre");
                }
                if (tipo == null || modalidad == null) {
                    throw new ClubException ("Debe especificar el tipo y la modalidad del torneo");
                }
                if (deporte == null || deporte.isBlank()|| categoria == null || categoria.isBlank()){
                    throw new ClubException ("Debe tener un deporte y una categoria o nivel");
                }
                if (cupos <=0){
                    throw new ClubException ("El torneo debe tener al menos un cupo");
                }
                if (fecha == null){
                    throw new ClubException ("Debe indicar la fecha del torneo");
                }
                if (tipo == TipoTorneo.competitivo && tarifa <=0){
                    throw new ClubException ("Al ser competitivo debe tener una tarifa mas alta que 0 ");
                }

                if (tipo == TipoTorneo.recreativo && valorBono <= 0){
                    throw new ClubException ("Un torneo recreativo debe tener un bono mayor que 0");
                }
                this.nombre = nombre.trim();
                this.tipo = tipo;
                this.modalidad = modalidad;
                this.deporte = deporte.trim();
                this.categoria = categoria.trim();
                this.cupos = cupos;
                this.tarifa = (tipo == TipoTorneo.recreativo) ? 0 : tarifa;
                this.fecha = fecha;
                this.estado = EstadoTorneo.EN_INSCRIPCION;
                this.preferencialLiberados = false;
                this.inscripciones = new ArrayList<>();
                this.valorBono = (tipo == TipoTorneo.recreativo) ? valorBono : 0;
            
            }

            // getters

            public String getNombre() {
                return nombre;
            }
        
            public TipoTorneo getTipo() {
                return tipo;
            }
        
            public Modalidad getModalidad() {
                return modalidad;
            }
        
            public String getDeporte() {
                return deporte;
            }
        
            public String getCategoria() {
                return categoria;
            }
        
            public int getCupos() {
                return cupos;
            }
        
            public double getTarifa() {
                return tarifa;
            }
        
            public LocalDate getFecha() {
                return fecha;
            }

             public double getValorBono() {
                return valorBono;
            }
        
            public EstadoTorneo getEstado() {
                return estado;
            }
        
            public List<InscripcionTorneo> getInscripciones() {
                return Collections.unmodifiableList(inscripciones);
            }
        
            @Override
            public String toString() {
                return nombre + " (" + tipo + ", " + estado + ")";
            }

            // inscripcion en los torneos 

            public InscripcionTorneo inscribirElJugador (Usuario participante, Usuario compañero, boolean mejorRanking) throws ClubException {
                validarUnaInscripcionAbierta ("inscribete");
                if(modalidad == Modalidad.CONJUNTO) {
                    throw new ClubException("Este torneo"+ nombre + "se juega en equipos, debes inscirbir un equipo completo");
                }
                if (participante == null){
                    throw new ClubException ("Denber insertar un jugador para inscribir");

                }
                if (modalidad == Modalidad.DOBLES && compañero == null) {
                    throw new ClubException("Un torneo de dobles necesita una pareja.");
                }
                if (modalidad == Modalidad.INDIVIDUAL && compañero != null) {
                    throw new ClubException("Este torneo es individual, no se inscribe con pareja.");
                }
                if (compañero != null && compañero == participante) {
                    throw new ClubException("La pareja debe ser otra persona.");
                }
                if (estaInscrito(participante) || estaInscrito(compañero)) {
                    throw new ClubException("Ya hay una inscripción de esa persona en " + nombre + ".");
                }
                double aPagar = tarifa;
                if (participante instanceof Empleado) {
                    validarEmpleado((Empleado) participante);
                    aPagar = 0;
                }
                if (compañero instanceof Empleado) {
                    validarEmpleado((Empleado) compañero);
                }
                TipoCupo cupo = asignarCupo(mejorRanking);
                InscripcionTorneo inscripcion = new InscripcionTorneo(participante, compañero, null, cupo, aPagar);
                inscripciones.add(inscripcion);
                return inscripcion;
            }

            public InscripcionTorneo inscripcionEquipos (Equipo equipo, boolean mejorRanking) throws ClubException{
                validarUnaInscripcionAbierta ("inscribe al equipo");
                if (modalidad != Modalidad.CONJUNTO){
                    throw new ClubException ("este torneo"+ nombre + " no se puede jugar en equipos de conjunto");

                }
                if  (!equipo.getDeporte().getNombre().equalsIgnoreCase(deporte)
                || !equipo.getCategoria().getNombre().equalsIgnoreCase(categoria)) {
                    throw new ClubException("El equipo " + equipo.getNombre() + " no es de " + deporte + " " + categoria + ".");
            }
                if (!equipo.cumpleMinimoJugadores()) {
                     throw new ClubException("El equipo " + equipo.getNombre()
                    + " no alcanza el mínimo de jugadores habilitados.");
            }
                if (estaInscrito(equipo)) {
                     throw new ClubException("El equipo " + equipo.getNombre() + " ya está inscrito.");
            }
            TipoCupo cupo = asignarCupo(mejorRanking);
            InscripcionTorneo inscripcion = new InscripcionTorneo(null, null, equipo, cupo, tarifa);
            inscripciones.add(inscripcion);
            return inscripcion;
    }

    // funciones que se necesitan para que funcione lo de arriba 
             public void validarEmpleado (Empleado e) throws ClubException {
                for (Turno t : e.getTurnos ()){
                    if (t.getDia() == fecha.getDayOfWeek()) {
                        throw new ClubException (e.getLogin()+ "tiene un turno este dia" + t.getDia () + "que es el dia del torneo asi que no puede inscribirse :()");
                    }
                }
             }

             public void validarUnaInscripcionAbierta (String inscrip) throws ClubException {
                if (estado != EstadoTorneo.EN_INSCRIPCION){
                    throw new ClubException ("No puedes"+ inscrip + 
                    
                    "pues el torneo" + nombre + "ya inicio o ya termino...");
                }
             }
    // premios del torneo 
            public double calcularPremio () throws ClubException {
                if (tipo != TipoTorneo.competitivo){
                    throw new ClubException (" Los torneos recreativos no tienen un premio monetario, es un bono");
                }
                return calcularRecaudo () * porcentaje_premio;
            }

            public double calcularRecaudo (){
                double total = 0;
                for ( InscripcionTorneo i : inscripciones){
                    total += i.getTarifaPagada();
                }
                return total;
            }

            

        // operaciones de consulta o sobre los jugadores 

            public InscripcionTorneo buscarinscrip (Usuario u) {
                for (InscripcionTorneo i : inscripciones){
                    if (i.esDe(u)) {
                        return i;
                    }
                }
                return null;
            }

            public InscripcionTorneo buscarequipo (Equipo e){
                for (InscripcionTorneo i : inscripciones){
                    if (i.esDe(e)){
                        return i;
                    }
                }
                return null;
            }

            public void retirarJugador(Usuario u) throws ClubException {
            validarUnaInscripcionAbierta("retirarte");
            InscripcionTorneo inscripcion = buscarinscrip(u);
            if (inscripcion == null) {
                throw new ClubException("Esa persona no está inscrita en " + nombre );
            }
            inscripciones.remove(inscripcion);
        }
    
            public void retirarEquipo(Equipo equipo) throws ClubException {
                validarUnaInscripcionAbierta("retirar al equipo");
                InscripcionTorneo inscripcion = buscarequipo(equipo);
                if (inscripcion == null) {
                    throw new ClubException("Ese equipo no está inscrito en " + nombre );
                }
                inscripciones.remove(inscripcion);
            }
        
            public boolean estaInscrito(Usuario u) {
                return buscarinscrip(u) != null;
            }
        
            public boolean estaInscrito(Equipo e) {
                return buscarequipo(e) != null;
            }

   

        // operaciones pqra saber lo de los cupos 

            public static int calcularCuposPreferenciales (int cuposTotales){
                return (cuposTotales + 4) / 5;
            }
            public int getCuposPreferenciales(){
                return calcularCuposPreferenciales(cupos);
            }
            public int getCuposLibres(){
                return cupos - inscripciones.size();
            }
            public int getCuposRegularesLibres (){
                return getCuposLibres() - getCuposPreferencialesLibres ();
            }
            private int conteoCupos (TipoCupo tipoCupo) {
                int total = 0;
                for(InscripcionTorneo i : inscripciones){
                    if(i.getTipoCupo()==tipoCupo){
                        total ++;
                    }
                }
                return total;
            }

            public void iniciar() throws ClubException {
            if (estado != EstadoTorneo.EN_INSCRIPCION) {
                throw new ClubException("El torneo " + nombre + " ya inició.");
            }
            if (inscripciones.size() < 2) {
                throw new ClubException("Se necesitan al menos 2 inscritos para iniciar el torneo.");
            }
            liberarCuposPreferenciales();
            estado = EstadoTorneo.EN_CURSO;
             }

            public void liberarCuposPreferenciales() throws ClubException {
                validarUnaInscripcionAbierta ("liberar cupos preferenciales");
                preferencialLiberados = true;
            }

            public void liberarSiCorresponde(LocalDate hoy) {
                if (estado == EstadoTorneo.EN_INSCRIPCION && !preferencialLiberados
                    && !hoy.isBefore(fecha.minusDays(1))) {
                    preferencialLiberados = true;
                }
            }
            public boolean isPreferencialLiberados() {
                return preferencialLiberados;
            }
    
            public void finalizar() throws ClubException {
                if (estado != EstadoTorneo.EN_CURSO) {
                    throw new ClubException("Solo se puede finalizar un torneo que está en curso.");
                }
                estado = EstadoTorneo.FINALIZADO;
            }
            private TipoCupo asignarCupo(boolean mejorRanking) throws ClubException {
            if (mejorRanking && getCuposPreferencialesLibres() > 0) {
                return TipoCupo.preferencial;
            }
            if (getCuposRegularesLibres() > 0) {
                return TipoCupo.regular;
            }
            if (getCuposLibres() == 0) {
                throw new ClubException("El torneo " + nombre + " no tiene cupos disponibles.");
            }
            throw new ClubException("Los cupos que quedan en " + nombre
                + " son preferenciales y solo son para los mejores del ranking.");
            }
            public int getCuposPreferencialesLibres() {
                if (preferencialLiberados) {
                    return 0;
                }
                return Math.max(0, getCuposPreferenciales() - conteoCupos(TipoCupo.preferencial));
            }
    // Nuevo para persistencia 
             public void restaurarEstado(EstadoTorneo estadoGuardado) {
                this.estado = estadoGuardado;
                if (estadoGuardado != EstadoTorneo.EN_INSCRIPCION) {
            this.preferencialLiberados = true;
        }
    }

    // Nuevo para persistencia 
            public void restaurarInscripcion(InscripcionTorneo inscripcion) {
                if (inscripcion != null) {
                inscripciones.add(inscripcion);
        }
    }

            public void restaurarLiberados(boolean liberados) {
                if (liberados) {
                    this.preferencialLiberados = true;
                }
            }

            public void restaurarEncuentro(EncuentroTorneo e) {
                if (e != null) {
                    encuentros.add(e);
                }
            }

            public void restaurarPremio(PremiosTorneo p) {
                if (p != null) {
                    premios.add(p);
                }
            }

            public void restaurarGanador(Usuario u, Equipo e) {
                this.ganador = u;
                this.equipoGanador = e;
            }


    // Registrar un encuentro o resultado en el historial
     public void registrarEncuentro(String descripcionEncuentro) {
        historialEncuentros.add(descripcionEncuentro);
    }
    public EncuentroTorneo programarEncuentro (InscripcionTorneo uno, InscripcionTorneo dos) throws ClubException {
        if (estado != EstadoTorneo.EN_CURSO) {
            throw new ClubException("Solo se pueden programar encuentros en un torneo en curso.");
        }
        if (uno == null || dos == null || uno == dos) {
            throw new ClubException("Un encuentro necesita dos participantes distintos.");
        }
        if (!inscripciones.contains(uno) || !inscripciones.contains(dos)) {
            throw new ClubException("Ambos participantes deben estar inscritos en " + nombre + ".");
        }
        EncuentroTorneo e = new EncuentroTorneo(encuentros.size() + 1, uno, dos);
        encuentros.add(e);
        historialEncuentros.add("Registrado " + e);
        return e;
    }
    public void registrarResultado(int numero, int puntos1, int puntos2) throws ClubException {
        if (estado != EstadoTorneo.EN_CURSO) {
            throw new ClubException("Solo se registran resultados en un torneo en curso.");
        }
        if (puntos1 < 0 || puntos2 < 0) {
            throw new ClubException("El marcador no puede ser negativo.");
        }
        EncuentroTorneo e = buscarEncuentro(numero);
        if (e == null) {
            throw new ClubException("No existe el encuentro " + numero + " en " + nombre + ".");
        }
        if (e.isJugado()) {
            throw new ClubException("El encuentro " + numero + " ya tiene resultado.");
        }
        e.registrar(puntos1, puntos2);
        historialEncuentros.add("Resultado " + e);
    }

    public EncuentroTorneo buscarEncuentro(int numero) {
        for (EncuentroTorneo e : encuentros) {
            if (e.getNumero() == numero) {
                return e;
            }
        }
        return null;
    }

    // Consultar el historial detallado (requerimiento)
    public List<String> getHistorialEncuentros() {
        return Collections.unmodifiableList(historialEncuentros);
    }

    public Usuario getGanador() {
        return ganador;
    }

    public Equipo getEquipoGanador() {
        return equipoGanador;
    }

    public List<EncuentroTorneo> getEncuentros() {
        return Collections.unmodifiableList(encuentros);
    }

    public List<PremiosTorneo> getPremios() {
        return Collections.unmodifiableList(premios);
    }

    public double getPremioEntregado() {
        double total = 0;
        for (PremiosTorneo prem : premios) {
            if (prem.getTipo() == TipoPremio.EFECTIVO) {
                total += prem.getValor();
            }
        }
        return total;
    }

    // Nuevo método para finalizar el torneo con un ganador específico
    public void finalizarTorneo(Usuario ganadorUsuario, Equipo ganadorEquipo) throws ClubException {
        if (estado != EstadoTorneo.EN_CURSO) {
            throw new ClubException("Solo se puede finalizar un torneo en curso.");
        }
        List<Usuario> ganadores = new ArrayList<>();
        if (modalidad == Modalidad.CONJUNTO) {
            if (ganadorEquipo == null || !estaInscrito(ganadorEquipo)) {
                throw new ClubException("especificar un equipo ganador válido que esté inscrito en el torneo.");
            }
            ganadores.addAll(ganadorEquipo.getJugadores());
        } else {
            if (ganadorUsuario == null || !estaInscrito(ganadorUsuario)) {
                throw new ClubException("Debe especificar un participante ganador válido que esté inscrito en el torneo.");
            }
            InscripcionTorneo ins = buscarinscrip(ganadorUsuario);
            ganadores.add(ins.getParticipante());
            if (ins.getCompañero() != null) {
                ganadores.add(ins.getCompañero());
            }
        }
        repartirPremios(ganadores);
        this.ganador = ganadorUsuario;
        this.equipoGanador = ganadorEquipo;
        estado = EstadoTorneo.FINALIZADO;
    }


private void repartirPremios (List <Usuario> ganadores) throws ClubException {
    if (tipo == TipoTorneo.recreativo) {
            for (Usuario u : ganadores) {
                if (u instanceof Usuarios.Socio) {
                    ((Usuarios.Socio) u).agregarBonoDescuento(new BonoDescuento(valorBono, nombre));
                    premios.add(new PremiosTorneo(u, TipoPremio.BONO, valorBono));
                    historialEncuentros.add("Bono de descuento de $" + (long) valorBono + " para el jugador " + u.getLogin());
                }
            }
            return;
        }
        double parte = calcularPremio() / ganadores.size();
        for (Usuario u : ganadores) {
            if (u instanceof Empleado) {
                historialEncuentros.add(u.getLogin() + " (por ser empleado no recibe premio en efectivo)");
            } else {
                premios.add(new PremiosTorneo(u, TipoPremio.EFECTIVO, parte));
                historialEncuentros.add("Premio de $" + (long) parte + " para el usuario " + u.getLogin());
            }
        }
}
    
// tabla para saber las posiciones 
public List<PosicionesTorneo> getPosiciones() {
        List<PosicionesTorneo> tabla = new ArrayList<>();
        for (InscripcionTorneo i : inscripciones) {
            PosicionesTorneo p = new PosicionesTorneo(i);
            for (EncuentroTorneo e : encuentros) {
                if (!e.isJugado()) {
                    continue;
                }
                if (e.getuno() == i) {
                    p.registrar(e.getPuntos1(), e.getPuntos2());
                } else if (e.getdos() == i) {
                    p.registrar(e.getPuntos2(), e.getPuntos1());
                }
            }
            tabla.add(p);
        }
        tabla.sort((a, b) -> a.getPuntos() != b.getPuntos()
                ? Integer.compare(b.getPuntos(), a.getPuntos())
                : Integer.compare(b.getDiferencia(), a.getDiferencia()));
        return tabla;
    }
}


                
                