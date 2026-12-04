package Interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import Usuarios.Usuario;

public abstract class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    protected final SesionClub sesion;
    protected final Usuario usuario;

    private final DefaultListModel<String> modeloMenu = new DefaultListModel<>();
    private final JList<String> menu = new JList<>(modeloMenu);
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final List<JPanel> paneles = new ArrayList<>();

    protected VentanaPrincipal(SesionClub sesion, Usuario usuario, String rol) {
        super("Club Deportivo Séneca - " + rol + ": " + usuario.getLogin());
        this.sesion = sesion;
        this.usuario = usuario;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar(false);
            }
        });

        menu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menu.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && menu.getSelectedIndex() >= 0) {
                mostrarPanel(menu.getSelectedIndex());
            }
        });

        JLabel quien = new JLabel(rol + ": " + usuario.getLogin());
        quien.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JButton cerrarSesion = new JButton("Cerrar sesión");
        cerrarSesion.addActionListener(e -> cerrar(true));

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(quien, BorderLayout.NORTH);
        JScrollPane desplazable = new JScrollPane(menu);
        desplazable.setPreferredSize(new Dimension(280, 400));
        lateral.add(desplazable, BorderLayout.CENTER);
        lateral.add(cerrarSesion, BorderLayout.SOUTH);

        add(lateral, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
    }

    //agrega una nueva opcion al menu de la pagina principal
    protected void agregarOpcion(String titulo, JPanel panel) {
        modeloMenu.addElement(titulo);
        paneles.add(panel);
        contenido.add(panel, String.valueOf(paneles.size() - 1));
    }
    

    // dice que panel mostrar de cauerdo a la info 
	protected void mostrarPanel(int indice) {
	    cartas.show(contenido, String.valueOf(indice));
	}
	
	protected void cerrar(boolean cerrarSesion) {
	    dispose();
	}


    //abre la opcion seleccionada por el usuario
    protected void abrir() {
        setSize(1100, 700);
    }}