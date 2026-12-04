package Paneles;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.BoxLayout;

import Interfaz.Actualizar;
import Interfaz.Opciones;
import Interfaz.ventanaAvisos;
import TiendaCafeteria.Bebida;
import TiendaCafeteria.Cafeteria;
import TiendaCafeteria.Snack;
import TiendaCafeteria.Venta;
import Usuarios.Socio;
import club.Club;
import Torneos.BonoDescuento;

// arma el pedido, confirma los alérgenos y llama a {@code Cafeteria.vender}. 
public class PanelCompraCafeteria extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Socio socio;
    private final List<Bebida> bebidasElegidas = new ArrayList<>();
    private final List<Snack> snacksElegidos = new ArrayList<>();

    private final JComboBox<Opciones> bebidas = new JComboBox<>();
    private final JComboBox<Opciones> snacks = new JComboBox<>();
    private final JTextField propina = new JTextField(8);
    private final JLabel propinaSugerida = new JLabel(" ");
    private final JTextField puntos = new JTextField(6);
    private final JLabel puntosActuales = new JLabel();
    private final JComboBox<Opciones> bonos = new JComboBox<>();
    private final JTextArea resumenPedido = new JTextArea(6, 40);
    private final JTextArea salida = new JTextArea();
    

    public PanelCompraCafeteria(Club club, Socio socio) {
        this.club = club;
        this.socio = socio;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Comprar en la cafetería");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JButton agregarBebida = new JButton("Agregar bebida");
        agregarBebida.addActionListener(e -> {
            if (bebidas.getSelectedItem() != null) {
                bebidasElegidas.add((Bebida) ((Opciones) bebidas.getSelectedItem()).getValor());
                mostrarPedido();
            }
        });
        JButton agregarSnack = new JButton("Agregar snack");
        agregarSnack.addActionListener(e -> {
            if (snacks.getSelectedItem() != null) {
                snacksElegidos.add((Snack) ((Opciones) snacks.getSelectedItem()).getValor());
                mostrarPedido();
            }
        });
        JButton vaciar = new JButton("Vaciar pedido");
        vaciar.addActionListener(e -> {
            bebidasElegidas.clear();
            snacksElegidos.clear();
            mostrarPedido();
        });
        JButton comprar = new JButton("Comprar");
        comprar.addActionListener(e -> comprar());

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Bebida:"));
        fila1.add(bebidas);
        fila1.add(agregarBebida);
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(new JLabel("Snack:"));
        fila2.add(snacks);
        fila2.add(agregarSnack);
                JPanel fila3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila3.add(new JLabel("Propina:"));
        fila3.add(propina);
        fila3.add(propinaSugerida);
        JPanel filaDescuento = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaDescuento.add(new JLabel("Puntos a usar (opcional):"));
        filaDescuento.add(puntos);
        filaDescuento.add(puntosActuales);
        filaDescuento.add(new JLabel("   o bono de torneo:"));
        filaDescuento.add(bonos);

        JPanel fila4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila4.add(vaciar);
        fila4.add(comprar);

        JPanel filaTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaTitulo.add(titulo);

        // Arriba: título y controles, uno debajo del otro
        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.add(filaTitulo);
        arriba.add(fila1);
        arriba.add(fila2);
        arriba.add(fila3);
        arriba.add(filaDescuento);
        arriba.add(fila4);

        resumenPedido.setEditable(false);
        salida.setEditable(false);
        salida.setRows(4);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);

        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(resumenPedido), BorderLayout.CENTER);
        add(new JScrollPane(salida), BorderLayout.SOUTH);

        actualizar();
    }

    // ------------------------------------------------------------------

    public void actualizar() {
        Cafeteria cafe = club.getCafeteria();
        bebidas.removeAllItems();
        for (Opciones o : Opciones.de(cafe.getBebidas(), b -> b.getNombre()
                + (b.isCaliente() ? " (caliente)" : " (fría)") + " - $" + (long) b.getPrecio())) {
            bebidas.addItem(o);
        }
        snacks.removeAllItems();
        for (Opciones o : Opciones.de(cafe.getSnacks(), s -> s.getNombre() + " - $" + (long) s.getPrecio()
                + (s.tieneAlergenos() ? " (alérgenos: " + s.getAlergenos() + ")" : ""))) {
            snacks.addItem(o);
        }
        bonos.removeAllItems();
        bonos.addItem(new Opciones(null, "Sin bono"));
        for (BonoDescuento b : socio.getBonosDisponibles()) {
            if (!b.isUsado()) {
                bonos.addItem(new Opciones(b, "$" + (long) b.getValor() + " (de " + b.getOrigenTorneo() + ")"));
            }
        }
        puntosActuales.setText("Tienes " + socio.getPuntosFidelidad() + " puntos");
        mostrarPedido();
    }

    private double subtotal() {
        double total = 0;
        for (Bebida b : bebidasElegidas) {
            total += b.getPrecio();
        }
        for (Snack s : snacksElegidos) {
            total += s.getPrecio();
        }
        return total;
    }

    private void mostrarPedido() {
        Cafeteria cafe = club.getCafeteria();
        StringBuilder sb = new StringBuilder();
        if (bebidasElegidas.isEmpty() && snacksElegidos.isEmpty()) {
            sb.append("Tu pedido está vacío.");
        } else {
            for (Bebida b : bebidasElegidas) {
                sb.append("- ").append(b.getNombre()).append("  $").append((long) b.getPrecio()).append('\n');
            }
            for (Snack s : snacksElegidos) {
                sb.append("- ").append(s.getNombre()).append("  $").append((long) s.getPrecio()).append('\n');
            }
            double subtotal = subtotal();
            sb.append("\nSubtotal: $").append((long) subtotal);
            sb.append("\nImpuesto al consumo (8%): $").append((long) cafe.calcularImpuestoConsumo(subtotal));
        }
        resumenPedido.setText(sb.toString());
        propinaSugerida.setText("Sugerida (10%): $" + (long) cafe.calcularPropinaSugerida(subtotal())
                + "  — si lo dejas vacío se usa la sugerida");
    }

    private double leerPropina() {
        String texto = propina.getText().trim();
        if (texto.isEmpty()) {
            return club.getCafeteria().calcularPropinaSugerida(subtotal());
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La propina debe ser un número, por ejemplo 2000.");
        }
    }

        private void comprar() {
        try {
            if (bebidasElegidas.isEmpty() && snacksElegidos.isEmpty()) {
                ventanaAvisos.error(this, "Agrega al menos una bebida o un snack.");
                return;
            }
            Cafeteria cafe = club.getCafeteria();

            boolean confirmados = true;
            List<String> avisos = cafe.informarAlergenos(snacksElegidos);
            if (!avisos.isEmpty()) {
                confirmados = ventanaAvisos.confirmar(this,
                        "ATENCIÓN:\n" + String.join("\n", avisos) + "\n\n¿Confirmas que quieres comprarlos?");
                if (!confirmados) {
                    salida.setText("Compra cancelada.");
                    return;
                }
            }
            
            Opciones opcionBono = (Opciones) bonos.getSelectedItem();
            BonoDescuento bono = (opcionBono == null) ? null : (BonoDescuento) opcionBono.getValor();

            
            Venta venta = cafe.vender(socio, new ArrayList<>(bebidasElegidas), new ArrayList<>(snacksElegidos),
                    leerPropina(), confirmados, LocalDateTime.now(), leerPuntos(), bono);

        
            salida.setText("Compra realizada. Descuento: $" + (long) venta.getDescuento()
                    + "  Total: $" + (long) venta.calcularTotal()
                    + "\nPuntos actuales: " + socio.getPuntosFidelidad());
            bebidasElegidas.clear();
            snacksElegidos.clear();
            propina.setText("");
            puntos.setText(""); 
            actualizar();        
        } catch (RuntimeException ex) {
            ventanaAvisos.error(this, ex);
        }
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
}
