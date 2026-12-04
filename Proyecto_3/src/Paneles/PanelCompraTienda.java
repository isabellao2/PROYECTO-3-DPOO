package Paneles;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.BoxLayout;

import Interfaz.Actualizar;
import Interfaz.Opciones;
import Interfaz.ventanaAvisos;
import TiendaCafeteria.Articulo;
import TiendaCafeteria.TiendaDeportiva;
import TiendaCafeteria.Venta;
import Torneos.BonoDescuento;
import Usuarios.Empleado;
import Usuarios.Socio;
import Usuarios.Usuario;
import club.Club;

//  arma un carrito y llama a {@code TiendaDeportiva.vender}. 
public class PanelCompraTienda extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Usuario comprador;
    private final Map<Articulo, Integer> carrito = new LinkedHashMap<>();

    private final JComboBox<Opciones> articulos = new JComboBox<>();
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final JTextField codigo = new JTextField(12);
    private final JCheckBox codigoPropio = new JCheckBox("Usar mi propio código de empleado");
    private final JTextField puntos = new JTextField(6);
    private final JLabel puntosActuales = new JLabel();
    private final JTextArea resumenCarrito = new JTextArea(6, 40);
    private final JTextArea salida = new JTextArea();
    private final JComboBox<Opciones> bonos = new JComboBox<>();

    public PanelCompraTienda(Club club, Usuario comprador) {
        this.club = club;
        this.comprador = comprador;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Comprar en la tienda");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JButton agregar = new JButton("Agregar a mi carrito");
        agregar.addActionListener(e -> agregarAlCarrito());
        JButton vaciar = new JButton("Vaciar carrito");
        vaciar.addActionListener(e -> {
            carrito.clear();
            mostrarCarrito();
        });
        JButton comprar = new JButton("Comprar");
        comprar.addActionListener(e -> comprar());

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Artículo:"));
        fila1.add(articulos);
        fila1.add(new JLabel("Cantidad:"));
        fila1.add(cantidad);
        fila1.add(agregar);
        fila1.add(vaciar);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(new JLabel("Código de descuento (opcional):"));
        fila2.add(codigo);
        if (comprador instanceof Empleado) {
            fila2.add(codigoPropio);
        }
        fila2.add(new JLabel("Puntos a usar (opcional):"));
        fila2.add(puntos);
        fila2.add(puntosActuales);

               JPanel fila3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (comprador instanceof Socio) {
            fila3.add(new JLabel("Bono de torneo (opcional):"));
            fila3.add(bonos);
        }
        fila3.add(comprar);

        JPanel filaTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaTitulo.add(titulo);

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.add(filaTitulo);
        arriba.add(fila1);
        arriba.add(fila2);
        arriba.add(fila3);

        resumenCarrito.setEditable(false);
        salida.setEditable(false);
        salida.setRows(5);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(resumenCarrito), BorderLayout.CENTER);
        add(new JScrollPane(salida), BorderLayout.SOUTH);

        actualizar();
    }

    // ------------------------------------------------------------------

    public void actualizar() {
        TiendaDeportiva tienda = club.getTienda();
        articulos.removeAllItems();
        for (Opciones o : Opciones.de(tienda.getArticulosDisponibles(), a -> a.getNombre() + " - $"
                + (long) a.getPrecio() + " (disponibles: " + a.getCantidadDisponible() + ")")) {
            articulos.addItem(o);
        }

        bonos.removeAllItems();
        bonos.addItem(new Opciones(null, "Sin bono"));
        if (comprador instanceof Socio) {
            for (BonoDescuento b : ((Socio) comprador).getBonosDisponibles()) {
                if (!b.isUsado()) {
                    bonos.addItem(new Opciones(b, "$" + (long) b.getValor() + " (de " + b.getOrigenTorneo() + ")"));
                }
            }
        }

        puntosActuales.setText("Tienes " + comprador.getPuntosFidelidad() + " puntos");
        mostrarCarrito();
    }

    private void agregarAlCarrito() {
        Opciones elegida = (Opciones) articulos.getSelectedItem();
        if (elegida == null) {
            return;
        }
        Articulo articulo = (Articulo) elegida.getValor();
        int cuantos = (Integer) cantidad.getValue();
        carrito.merge(articulo, cuantos, Integer::sum); 
        mostrarCarrito();
    }

    private void mostrarCarrito() {
        if (carrito.isEmpty()) {
            resumenCarrito.setText("Tu carrito está vacío.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        double subtotal = 0;
        for (Map.Entry<Articulo, Integer> item : carrito.entrySet()) {
            Articulo a = item.getKey();
            int cuantos = item.getValue();
            double valor = a.getPrecio() * cuantos;
            subtotal += valor;
            sb.append("- ").append(a.getNombre()).append(" x").append(cuantos)
              .append("  $").append((long) valor).append('\n');
        }
        sb.append("\nSubtotal: $").append((long) subtotal);
        sb.append("\nEl descuento y el IVA (19%) se calculan al comprar.");
        resumenCarrito.setText(sb.toString());
    }

    private int leerPuntos() {
        String texto = puntos.getText().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los puntos deben ser un número entero, por ejemplo 50.");
        }
    }

    private void comprar() {
        try {
            if (carrito.isEmpty()) {
                ventanaAvisos.error(this, "Agrega al menos un artículo al carrito.");
                return;
            }

            String cod = codigo.getText().trim();
            if (codigoPropio.isSelected() && comprador instanceof Empleado) {
                cod = ((Empleado) comprador).getCodigoDescuento();
            }
            if (cod.isEmpty()) {
                cod = null;
            }

            Opciones opcionBono = (Opciones) bonos.getSelectedItem();
            BonoDescuento bono = (opcionBono == null) ? null : (BonoDescuento) opcionBono.getValor();

            Venta venta = club.getTienda().vender(comprador, new LinkedHashMap<>(carrito), cod, leerPuntos(),
                    bono, club.getEmpleados(), LocalDate.now());

            salida.setText("Compra realizada."
                    + "\nSubtotal: $" + (long) venta.getValor()
                    + " | Descuento: $" + (long) venta.getDescuento()
                    + " | IVA: $" + (long) venta.getImpuesto()
                    + "\nTotal: $" + (long) venta.calcularTotal()
                    + "\nPuntos actuales: " + comprador.getPuntosFidelidad());

            carrito.clear();
            codigo.setText("");
            puntos.setText("");
            codigoPropio.setSelected(false);
            actualizar(); 
        } catch (RuntimeException ex) {
            ventanaAvisos.error(this, ex);
        }
    }
}
