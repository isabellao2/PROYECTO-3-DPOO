package Interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import Usuarios.Usuario;

public abstract class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final Color AZUL = new Color(31, 56, 100);        
    public static final Color AZUL_CLARO = new Color(214, 222, 240);

    protected final SesionClub sesion;
    protected final Usuario usuario;

    private final JTabbedPane pestanas = new JTabbedPane();
    private final Map<String, Seccion> secciones = new LinkedHashMap<>();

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
        
        add(crearBarraSuperior(rol), BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);

        // Al cambiar de pestaña se refresca la opción que se va a ver
        pestanas.addChangeListener(e -> {
            Component visible = pestanas.getSelectedComponent();
            for (Seccion s : secciones.values()) {
                if (s.vista == visible) {
                    s.refrescar();
                }
            }
        });

        pestanas.addTab("Inicio", crearInicio(rol));
    }

    // =================================================================
    // Lo que usan las ventanas hijas
    // =================================================================

    /** Agrega una opción dentro de un área. Si el área no existe, crea su pestaña. */
    protected void agregarOpcion(String seccion, String titulo, JPanel panel) {
        Seccion s = secciones.get(seccion);
        if (s == null) {
            s = new Seccion();
            secciones.put(seccion, s);
            pestanas.addTab(seccion, s.vista);
        }
        s.agregar(titulo, panel);
    }

    /** Versión anterior (sin área): las opciones quedan en la pestaña "Opciones". */
    protected void agregarOpcion(String titulo, JPanel panel) {
        agregarOpcion("Opciones", titulo, panel);
    }

    /** Muestra la ventana en la pestaña Inicio. */
    protected void abrir() {
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setVisible(true);
        pestanas.setSelectedIndex(0);
    }

    /** Guarda los datos; si es "Cerrar sesión" vuelve al login, si es la X termina el programa. */
    protected void cerrar(boolean cerrarSesion) {
        try {
            sesion.guardar();
        } catch (Exception e) {
            boolean igual = ventanaAvisos.confirmar(this,
                    "No se pudieron guardar los datos: " + e.getMessage() + "\n¿Quieres cerrar de todas formas?");
            if (!igual) {
                return;
            }
        }
        dispose();
        if (cerrarSesion) {
            sesion.volverAlLogin();
        } else {
            System.exit(0);
        }
    }

    // =================================================================
    // Partes de la ventana
    // =================================================================

    private JPanel crearBarraSuperior(String rol) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(AZUL);
        barra.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel nombreClub = new JLabel("Club Deportivo Séneca");
        nombreClub.setForeground(Color.WHITE);
        nombreClub.setFont(nombreClub.getFont().deriveFont(Font.BOLD, 17f));
        barra.add(nombreClub, BorderLayout.WEST);

        JButton botonUsuario = new JButton(usuario.getLogin() + " (" + rol + ")  \u25BC");
        botonUsuario.setForeground(Color.WHITE);
        botonUsuario.setContentAreaFilled(false);
        botonUsuario.setBorderPainted(false);
        botonUsuario.setFocusPainted(false);
        botonUsuario.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPopupMenu menuUsuario = new JPopupMenu();
        menuUsuario.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
        itemCerrarSesion.setFont(itemCerrarSesion.getFont().deriveFont(14f));
        itemCerrarSesion.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        itemCerrarSesion.addActionListener(e -> cerrar(true));
        menuUsuario.add(itemCerrarSesion);

        // El menú aparece justo debajo del botón y con su mismo ancho
        botonUsuario.addActionListener(e -> {
            menuUsuario.setPopupSize(botonUsuario.getWidth(), menuUsuario.getPreferredSize().height);
            menuUsuario.show(botonUsuario, 0, botonUsuario.getHeight());
        });
        barra.add(botonUsuario, BorderLayout.EAST);
        return barra;
    }

    /** Pantalla de bienvenida. Después la decoramos con resúmenes según el rol. */
    private JPanel crearInicio(String rol) {
        JPanel inicio = new JPanel();
        inicio.setLayout(new BoxLayout(inicio, BoxLayout.Y_AXIS));
        inicio.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel saludo = new JLabel("Bienvenido, " + usuario.getLogin());
        saludo.setFont(saludo.getFont().deriveFont(Font.BOLD, 26f));
        saludo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detalle = new JLabel("Entraste como " + rol + ". Elige un área en las pestañas de arriba.");
        detalle.setFont(detalle.getFont().deriveFont(15f));
        detalle.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);

        inicio.add(saludo);
        inicio.add(detalle);
        return inicio;
    }

    // =================================================================
    // Un área (pestaña): lista de opciones a la izquierda + contenido a la derecha
    // =================================================================

    private static class Seccion {
        private final DefaultListModel<String> modelo = new DefaultListModel<>();
        private final JList<String> lista = new JList<>(modelo);
        private final CardLayout cartas = new CardLayout();
        private final JPanel contenido = new JPanel(cartas);
        private final List<JPanel> paneles = new ArrayList<>();
        private final JScrollPane desplazable = new JScrollPane(lista);
        private final JPanel vista = new JPanel(new BorderLayout());

        Seccion() {
            lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            lista.setFixedCellHeight(32);
            lista.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            lista.setSelectionBackground(AZUL_CLARO);
            lista.setSelectionForeground(AZUL);
            lista.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && lista.getSelectedIndex() >= 0) {
                    mostrar(lista.getSelectedIndex());
                }
            });
            desplazable.setPreferredSize(new Dimension(240, 400));
            vista.add(desplazable, BorderLayout.WEST);
            vista.add(contenido, BorderLayout.CENTER);
        }

        void agregar(String titulo, JPanel panel) {
            modelo.addElement(titulo);
            paneles.add(panel);
            contenido.add(panel, String.valueOf(paneles.size() - 1));
            // Si el área tiene una sola opción, no hace falta la lista
            desplazable.setVisible(modelo.size() > 1);
        }

        void mostrar(int indice) {
            cartas.show(contenido, String.valueOf(indice));
            JPanel panel = paneles.get(indice);
            if (panel instanceof Actualizar) {
                ((Actualizar) panel).actualizar();
            }
        }

        // Al entrar a la pestaña: selecciona la primera opción, o refresca la que ya estaba. */
        void refrescar() {
            if (modelo.isEmpty()) {
                return;
            }
            if (lista.getSelectedIndex() < 0) {
                lista.setSelectedIndex(0);
            } else {
                mostrar(lista.getSelectedIndex());
            }
        }
    }
}