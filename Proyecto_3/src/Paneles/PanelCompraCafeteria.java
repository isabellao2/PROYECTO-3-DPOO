package Interfaz;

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

import TiendaCafeteria.Bebida;
import TiendaCafeteria.Cafeteria;
import TiendaCafeteria.Snack;
import TiendaCafeteria.Venta;
import Usuarios.Socio;
import club.Club;

// arma el pedido, confirma los alérgenos y llama a {@code Cafeteria.vender}. 
public class PanelCompraCafeteria extends JPanel implements Actualizable {

    private static final long serialVersionUID = 1L;

    private final Club club;
    private final Socio socio;
    private final List<Bebida> bebidasElegidas = new ArrayList<>();
    private final List<Snack> snacksElegidos = new ArrayList<>();

    private final JComboBox<Opcion> bebidas = new JComboBox<>();
    private final JComboBox<Opcion> snacks = new JComboBox<>();
    private final JTextField propina = new JTextField(8);
    private final JLabel propinaSugerida = new JLabel(" ");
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
                bebidasElegidas.add((Bebida) ((Opcion) bebidas.getSelectedItem()).getValor());
                mostrarPedido();
            }
        });
        JButton agregarSnack = new JButton("Agregar snack");
        agregarSnack.addActionListener(e -> {
            if (snacks.getSelectedItem() != null) {
                snacksElegidos.add((Snack) ((Opcion) snacks.getSelectedItem()).getValor());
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
    }}