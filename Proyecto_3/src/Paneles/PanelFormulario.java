package Paneles;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import java.time.LocalTime;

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
import Interfaz.ventanaAvisos;

/**
 * Plantilla de formulario: título, campos, un botón y un área de resultado.
 * Cada opción del menú dice qué campos tiene (agregarTexto, agregarCombo...)
 * y qué hacer al presionar el botón (la Accion). La Accion llama al dominio.
 */
public class PanelFormulario extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    //Lo que hace el botón. Devuelve el texto que se muestra como resultado. 
    public interface Accion {
        String ejecutar(PanelFormulario formulario);
    }

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JTextArea salida = new JTextArea();
    private final Map<String, JComponent> componentes = new LinkedHashMap<>();
    private final Map<String, String> etiquetas = new LinkedHashMap<>();
    private final Map<String, Supplier<List<Opciones>>> origenes = new LinkedHashMap<>();
    private final Accion accion;
    private final JButton boton;
    private boolean ejecutarAlMostrar;
    private int fila;

    public PanelFormulario(String titulo, String descripcion, String textoBoton, Accion accion) {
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
        formulario.add(campos, BorderLayout.WEST);
        JPanel filaBoton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaBoton.add(boton);
        formulario.add(filaBoton, BorderLayout.SOUTH);
        arriba.add(formulario, BorderLayout.SOUTH);

        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(salida), BorderLayout.CENTER);

        boton.addActionListener(e -> ejecutar());
    }

    // =================================================================
    // Construcción: agregar campos (cada uno devuelve 'this' para encadenar)
    // =================================================================

    public PanelFormulario agregarTexto(String clave, String etiqueta) {
        return agregarCampo(clave, etiqueta, new JTextField(25));
    }

    public PanelFormulario agregarClave(String clave, String etiqueta) {
        return agregarCampo(clave, etiqueta, new JPasswordField(25));
    }

    public PanelFormulario agregarCasilla(String clave, String etiqueta) {
        return agregarCampo(clave, etiqueta, new JCheckBox());
    }

    // El origen se vuelve a consultar cada vez que se muestra el panel. 
    public PanelFormulario agregarCombo(String clave, String etiqueta, Supplier<List<Opciones>> origen) {
        JComboBox<Opciones> combo = new JComboBox<>();
        origenes.put(clave, origen);
        agregarCampo(clave, etiqueta, combo);
        llenarCombo(clave);
        return this;
    }

    // Para listados: la acción se ejecuta sola cada vez que se abre el panel. 
    public PanelFormulario ejecutarAlMostrar() {
        this.ejecutarAlMostrar = true;
        return this;
    }

    private PanelFormulario agregarCampo(String clave, String etiqueta, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = fila;

        c.gridx = 0;
        campos.add(new JLabel(etiqueta + ":"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        campos.add(componente, c);

        componentes.put(clave, componente);
        etiquetas.put(clave, etiqueta);
        fila++;
        return this;
    }

    // =================================================================
    // Lectura: la Accion usa estos métodos para obtener lo que escribió el usuario
    // =================================================================

    public String leerTexto(String clave) {
        String texto = textoDe(clave);
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Llena el campo \"" + etiquetas.get(clave) + "\".");
        }
        return texto;
    }

    /** Igual que leerTexto, pero si está vacío devuelve null en vez de error. */
    public String leerTextoOpcional(String clave) {
        String texto = textoDe(clave);
        return texto.isEmpty() ? null : texto;
    }

    public int leerEntero(String clave) {
        String texto = leerTexto(clave);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe ser un número entero.");
        }
    }

    public double leerDecimal(String clave) {
        String texto = leerTexto(clave).replace(',', '.');
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe ser un número.");
        }
    }

    public LocalDate leerFecha(String clave) {
        String texto = leerTexto(clave);
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe tener el formato AAAA-MM-DD.");
        }
    }

    public LocalDateTime leerFechaHora(String clave) {
        String texto = leerTexto(clave).replace(' ', 'T');
        try {
            return LocalDateTime.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave)
                    + "\" debe tener el formato AAAA-MM-DDTHH:MM, por ejemplo 2026-12-04T10:00.");
        }
    }

    public LocalTime leerHora(String clave) {
        String texto = leerTexto(clave);
        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe tener el formato HH:MM");
        }
    }

    public boolean leerCasilla(String clave) {
        return ((JCheckBox) componente(clave)).isSelected();
    }

  
    public <T> T leerOpcion(String clave, Class<T> tipo) {
        Opciones elegida = (Opciones) combo(clave).getSelectedItem();
        if (elegida == null || elegida.getValor() == null) {
            throw new IllegalArgumentException("Elige una opción en \"" + etiquetas.get(clave) + "\".");
        }
        return tipo.cast(elegida.getValor());
    }

    // =================================================================
    // Ejecución y actualización
    // =================================================================

    // Corre la acción: si sale bien muestra el resultado; si el dominio la rechaza, muestra el error. 
    private void ejecutar() {
        try {
            String resultado = accion.ejecutar(this);
            salida.setText(resultado == null ? "" : resultado);
            salida.setCaretPosition(0);
            recargarCombos(); // lo que se creó o borró debe aparecer en las listas
        } catch (RuntimeException ex) {
            ventanaAvisos.error(this, ex);
        }
    }

    // Se llama cada vez que el usuario abre este panel desde el menú. 
   
    public void actualizar() {
        recargarCombos();
        if (ejecutarAlMostrar) {
            ejecutar();
        }
    }

    private void recargarCombos() {
        for (String clave : origenes.keySet()) {
            llenarCombo(clave);
        }
    }

    // Vuelve a pedir las opciones y conserva lo que estaba elegido, si todavía existe. 
    private void llenarCombo(String clave) {
        JComboBox<Opciones> combo = combo(clave);
        Opciones antes = (Opciones) combo.getSelectedItem();
        Object valorAntes = (antes == null) ? null : antes.getValor();

        combo.removeAllItems();
        for (Opciones o : origenes.get(clave).get()) {
            combo.addItem(o);
            if (valorAntes != null && valorAntes.equals(o.getValor())) {
                combo.setSelectedItem(o);
            }
        }
    }

    // =================================================================
    // Auxiliares
    // =================================================================

    private JComponent componente(String clave) {
        JComponent c = componentes.get(clave);
        if (c == null) {
            throw new IllegalStateException("El formulario no tiene un campo llamado \"" + clave + "\".");
        }
        return c;
    }

    private String textoDe(String clave) {
        return ((JTextField) componente(clave)).getText().trim();
    }

    @SuppressWarnings("unchecked")
    private JComboBox<Opciones> combo(String clave) {
        return (JComboBox<Opciones>) componente(clave);
    }
}