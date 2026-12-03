package Usuarios;

import java.util.ArrayList;
import java.util.List;

import Excepciones.ClubException;

public class SugerenciaProducto {

    public enum Estado { PENDIENTE, APROBADA, RECHAZADA }

    private final Empleado empleado;
    private final String nombre;
    private final double precio;
    private final boolean esBebida;
    private final boolean caliente;          // solo importa si es bebida
    private final List<String> alergenos;    // solo importa si es snack
    private Estado estado;

    public SugerenciaProducto(Empleado empleado, String nombre, double precio, boolean esBebida,
            boolean caliente, List<String> alergenos) throws ClubException {
        if (nombre == null || nombre.isBlank()) {
            throw new ClubException("Escribe el nombre del producto que quieres sugerir.");
        }
        if (precio <= 0) {
            throw new ClubException("El precio debe ser mayor que cero.");
        }
        if (!esBebida && (alergenos == null || alergenos.isEmpty())) {
            throw new ClubException("Un snack necesita sus alérgenos. Si no tiene, escribe NINGUNO.");
        }
        this.empleado = empleado;
        this.nombre = nombre.trim();
        this.precio = precio;
        this.esBebida = esBebida;
        this.caliente = esBebida && caliente;
        this.alergenos = esBebida ? new ArrayList<String>() : new ArrayList<String>(alergenos);
        this.estado = Estado.PENDIENTE;
    }

    public Empleado getEmpleado() { return empleado; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public boolean esBebida() { return esBebida; }
    public boolean esCaliente() { return caliente; }
    public List<String> getAlergenos() { return alergenos; }
    public Estado getEstado() { return estado; }

    // Solo el Administrador (mismo paquete) cambia el estado
    void marcarAprobada() { this.estado = Estado.APROBADA; }
    void marcarRechazada() { this.estado = Estado.RECHAZADA; }

    @Override
    public String toString() {
        String tipo = esBebida ? (caliente ? "Bebida caliente" : "Bebida fría") : "Snack";
        String detalle = esBebida ? "" : " | alérgenos: " + String.join(", ", alergenos);
        return nombre + " | " + tipo + " | $" + precio + detalle + " | " + estado;
    }
}