package Paneles;


import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import Interfaz.Actualizar;
import Interfaz.Opciones;

// clase que da una plantilla para crear formularios como para el inicio de sesion o registro de los usuarios 
public class PanelFormularioInicio extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    
    public interface Accion {
        String ejecutar(PanelFormularioInicio formulario);
    }

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JTextArea salida = new JTextArea();
    private final Map<String, JComponent> componentes = new LinkedHashMap<>();
    private final Map<String, String> etiquetas = new LinkedHashMap<>();
    private final Map<String, Supplier<List<Opciones>>> origenes = new LinkedHashMap<>();
    private final Accion accion;
    private final JButton boton;
    private boolean ejecutarAlMostrar;
    private boolean refrescando;
    private int fila;

    public PanelFormularioInicio(String titulo, String descripcion, String textoBoton, Accion accion) {
        this.accion = accion;
        this.boton = new JButton(textoBoton);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(encabezado.getFont().deriveFont(Font.BOLD, 18f));
        JPanel arriba = new JPanel(new BorderLayout(4, 4));
        arriba.add(encabezado, BorderLayout.NORTH);
        if (descripcion != null && !descripcion.isEmpty()) {
            arriba.add(new JLabel(descripcion), BorderLayout.CENTER);
        }
        JPanel formulario = new JPanel(new BorderLayout(4, 4));
        formulario.add(campos, BorderLayout.CENTER);
        JPanel filaBoton = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        filaBoton.add(boton);
        formulario.add(filaBoton, BorderLayout.SOUTH);
        arriba.add(formulario, BorderLayout.SOUTH);

        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(salida), BorderLayout.CENTER); {
	
        }}

	@Override
	public void actualizar() {
		// TODO Auto-generated method stub
		
	}
	

}
