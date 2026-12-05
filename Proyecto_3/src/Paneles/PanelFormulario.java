package Paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JList;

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
 * Plantilla de formulario: título, campos, un botón y, debajo, el resultado.
 *  - Formularios: el resultado es una nota verde (salió bien) o roja (el sistema lo rechazó).
 *  - Listados (ejecutarAlMostrar): el resultado es un área de texto.
 *  - Opcionalmente, debajo de la nota puede ir un "registro" (por ejemplo, la tabla de jugadores).
 * Cada opción del menú dice qué campos tiene y qué hacer al presionar el botón (la Accion).
 */
public class PanelFormulario extends JPanel implements Actualizar {

    private static final long serialVersionUID = 1L;

    /** Lo que hace el botón. Devuelve el texto del resultado: "título\ndetalle". */
    public interface Accion {
        String ejecutar(PanelFormulario formulario);
    }

    private static final Color VERDE = new Color(29, 158, 117);
    private static final Color FONDO_VERDE = new Color(234, 246, 241);
    private static final Color ROJO = new Color(200, 60, 60);
    private static final Color FONDO_ROJO = new Color(252, 236, 236);

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final Map<String, JComponent> componentes = new LinkedHashMap<>();
    private final Map<String, String> etiquetas = new LinkedHashMap<>();
    private final Map<String, Supplier<List<Opciones>>> origenes = new LinkedHashMap<>();
    private final Map<String, JList<Opciones>> listas = new LinkedHashMap<>();
    private final Accion accion;
    private final JButton boton;
    private boolean ejecutarAlMostrar;
    private int fila;

    // Resultado
    private final JTextArea salida = new JTextArea();
    private final JScrollPane desplazableSalida = new JScrollPane(salida);
    private final JPanel nota = new JPanel(new BorderLayout(0, 2));
    private final JLabel notaTitulo = new JLabel();
    private final JLabel notaDetalle = new JLabel();
    private final JPanel zonaResultado = new JPanel(new BorderLayout(0, 12));
    private Actualizar registro;

    public PanelFormulario(String titulo, String descripcion, String textoBoton, Accion accion) {
        this.accion = accion;
        this.boton = new JButton(textoBoton);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Arriba: título, descripción, campos y botón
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
        add(arriba, BorderLayout.NORTH);

        // Debajo: la nota (oculta hasta que se presiona el botón)
        notaTitulo.setFont(notaTitulo.getFont().deriveFont(Font.BOLD, 14f));
        notaDetalle.setForeground(Color.DARK_GRAY);
        nota.add(notaTitulo, BorderLayout.NORTH);
        nota.add(notaDetalle, BorderLayout.CENTER);
        nota.setVisible(false);
        zonaResultado.add(nota, BorderLayout.NORTH);
        add(zonaResultado, BorderLayout.CENTER);

        salida.setEditable(false);
        salida.setLineWrap(true);
        salida.setWrapStyleWord(true);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        boton.addActionListener(e -> ejecutar());
    }

    // =================================================================
    // Construcción (cada método devuelve 'this' para encadenar)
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

    /** Lista desplegable. El origen se vuelve a consultar cada vez que se muestra el panel. */
    public PanelFormulario agregarCombo(String clave, String etiqueta, Supplier<List<Opciones>> origen) {
        JComboBox<Opciones> combo = new JComboBox<>();
        origenes.put(clave, origen);
        agregarCampo(clave, etiqueta, combo);
        llenarCombo(clave);
        return this;
    }

    /** Lista desplegable en la que también se puede escribir: mientras se escribe, se filtran las opciones. */
    public PanelFormulario agregarComboBuscable(String clave, String etiqueta, Supplier<List<Opciones>> origen) {
        agregarCombo(clave, etiqueta, origen);
        JComboBox<Opciones> combo = combo(clave);
        combo.setEditable(true);
        combo.setPrototypeDisplayValue(new Opciones(null, "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx")); // ancho cómodo para escribir
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                int tecla = e.getKeyCode();
                if (tecla == KeyEvent.VK_UP || tecla == KeyEvent.VK_DOWN || tecla == KeyEvent.VK_ENTER
                        || tecla == KeyEvent.VK_ESCAPE) {
                    return;
                }
                filtrar(clave, editor.getText());
            }
        });
        return this;
    }
       
     //Lista con casillas para marcar varias opciones (por ejemplo, los jugadores de una nómina).
    public PanelFormulario agregarListaMarcable(String clave, String etiqueta, Supplier<List<Opciones>> origen) {
        JList<Opciones> lista = new JList<>(new DefaultListModel<>());
        lista.setSelectionModel(new DefaultListSelectionModel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void setSelectionInterval(int desde, int hasta) {
                if (isSelectedIndex(desde)) {
                    removeSelectionInterval(desde, hasta);
                } else {
                    addSelectionInterval(desde, hasta);
                }
            }
        });
        lista.setCellRenderer((l, opcion, indice, marcada, foco) -> {
            JCheckBox casilla = new JCheckBox(opcion.getTexto(), marcada);
            casilla.setOpaque(false);
            return casilla;
        });
        JScrollPane desplazable = new JScrollPane(lista);
        desplazable.setPreferredSize(new Dimension(340, 150));
        listas.put(clave, lista);
        origenes.put(clave, origen);
        agregarCampo(clave, etiqueta, desplazable);
        llenarCombo(clave);
        return this;
    }

    /** Para listados: la acción se ejecuta sola cada vez que se abre el panel. */
    public PanelFormulario ejecutarAlMostrar() {
        this.ejecutarAlMostrar = true;
        zonaResultado.removeAll();
        zonaResultado.add(desplazableSalida, BorderLayout.CENTER);
        return this;
    }

    /** Pone un registro (por ejemplo una PanelTabla) debajo de la nota; se refresca después de cada acción. */
    public PanelFormulario conRegistro(JPanel panelRegistro) {
        zonaResultado.add(panelRegistro, BorderLayout.CENTER);
        if (panelRegistro instanceof Actualizar) {
            this.registro = (Actualizar) panelRegistro;
        }
        return this;
    }

    /** Cuando cambia el combo 'origen', se vuelven a cargar los combos 'destinos'. */
    public PanelFormulario alCambiar(String origen, String... destinos) {
        combo(origen).addActionListener(e -> {
            for (String d : destinos) {
                llenarCombo(d);
            }
        });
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

    public String leerTextoOpcional(String clave) {
        String texto = textoDe(clave);
        return texto.isEmpty() ? null : texto;
    }

    public int leerEntero(String clave) {
        try {
            return Integer.parseInt(leerTexto(clave));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe ser un número entero.");
        }
    }

    public double leerDecimal(String clave) {
        try {
            return Double.parseDouble(leerTexto(clave).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe ser un número.");
        }
    }

    /** Formato AAAA-MM-DD, por ejemplo 2026-12-04. */
    public LocalDate leerFecha(String clave) {
        try {
            return LocalDate.parse(leerTexto(clave));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe tener el formato AAAA-MM-DD.");
        }
    }

    /** Formato AAAA-MM-DDTHH:MM (también acepta un espacio en vez de la T). */
    public LocalDateTime leerFechaHora(String clave) {
        try {
            return LocalDateTime.parse(leerTexto(clave).replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave)
                    + "\" debe tener el formato AAAA-MM-DD HH:MM, por ejemplo 2026-12-04 10:00.");
        }
    }

    /** Formato HH:MM, por ejemplo 16:30. */
    public LocalTime leerHora(String clave) {
        try {
            return LocalTime.parse(leerTexto(clave));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("\"" + etiquetas.get(clave) + "\" debe tener el formato HH:MM, por ejemplo 16:30.");
        }
    }

    public boolean leerCasilla(String clave) {
        return ((JCheckBox) componente(clave)).isSelected();
    }

    //Lo marcado en una lista con casillas, en el orden en que aparece
    public <T> List<T> leerMarcados(String clave, Class<T> tipo) {
        List<T> marcados = new ArrayList<>();
        for (Opciones o : listas.get(clave).getSelectedValuesList()) {
            marcados.add(tipo.cast(o.getValor()));
        }
        return marcados;
    }
    //El objeto real (Equipo, Socio...) elegido o escrito en un combo. Si no hay, lanza error
    public <T> T leerOpcion(String clave, Class<T> tipo) {
        Opciones elegida = elegidaDe(clave);
        if (elegida == null || elegida.getValor() == null) {
            throw new IllegalArgumentException("Elige una opción válida en \"" + etiquetas.get(clave) + "\".");
        }
        return tipo.cast(elegida.getValor());
    }

    // Igual que leerOpcion, pero devuelve null si no hay nada (para combos que dependen de otro)
    public <T> T valorElegido(String clave, Class<T> tipo) {
        Opciones elegida = elegidaDe(clave);
        if (elegida == null || !tipo.isInstance(elegida.getValor())) {
            return null;
        }
        return tipo.cast(elegida.getValor());
    }

    // =================================================================
    // Ejecución y actualización
    // =================================================================

    private void ejecutar() {
        try {
            String resultado = accion.ejecutar(this);
            if (ejecutarAlMostrar) {
                salida.setText(resultado == null ? "" : resultado);
                salida.setCaretPosition(0);
            } else {
                mostrarNota(true, resultado);
            }
            recargarCombos();
            if (registro != null) {
                registro.actualizar();
            }
        } catch (RuntimeException ex) {
            if (ejecutarAlMostrar) {
                ventanaAvisos.error(this, ex);
            } else {
                String mensaje = ex.getMessage();
                mostrarNota(false, (mensaje == null || mensaje.isBlank()) ? "No se pudo completar la acción." : mensaje);
            }
        }
    }

    /** Se llama cada vez que el usuario abre este panel desde el menú. */
    @Override
    public void actualizar() {
        recargarCombos();
        if (registro != null) {
            registro.actualizar();
        }
        if (ejecutarAlMostrar) {
            ejecutar();
        } else {
            nota.setVisible(false);
        }
    }

    /** La primera línea del texto es el título de la nota y el resto el detalle. */
    private void mostrarNota(boolean exito, String texto) {
        if (texto == null || texto.isBlank()) {
            nota.setVisible(false);
            return;
        }
        String[] partes = texto.split("\n", 2);
        notaTitulo.setText(partes[0]);
        notaDetalle.setText(partes.length > 1 ? html(partes[1]) : "");
        notaDetalle.setVisible(partes.length > 1);

        Color color = exito ? VERDE : ROJO;
        notaTitulo.setForeground(color.darker());
        nota.setBackground(exito ? FONDO_VERDE : FONDO_ROJO);
        nota.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        nota.setVisible(true);
        zonaResultado.revalidate();
        zonaResultado.repaint();
    }

    private static String html(String texto) {
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html>" + seguro.replace("\n", "<br>") + "</html>";
    }

    // =================================================================
    // Combos
    // =================================================================

    private void recargarCombos() {
        for (String clave : origenes.keySet()) {
            llenarCombo(clave);
        }
    }

    //Vuelve a pedir las opciones y conserva lo que estaba elegido, si todavía existe (en las listas se desmarca todo). 
    private void llenarCombo(String clave) {
        if (listas.containsKey(clave)) {
            DefaultListModel<Opciones> modelo = (DefaultListModel<Opciones>) listas.get(clave).getModel();
            modelo.clear();
            for (Opciones o : origenes.get(clave).get()) {
                modelo.addElement(o);
            }
            return;
        }
        JComboBox<Opciones> combo = combo(clave);
        Opciones antes = elegidaDe(clave);
        Object valorAntes = (antes == null) ? null : antes.getValor();

        combo.removeAllItems();
        for (Opciones o : origenes.get(clave).get()) {
            combo.addItem(o);
            if (valorAntes != null && valorAntes.equals(o.getValor())) {
                combo.setSelectedItem(o);
            }
        }
    }

    //Deja en el combo solo las opciones que contienen lo escrito, sin borrar lo que el usuario lleva. 
    private void filtrar(String clave, String escrito) {
        JComboBox<Opciones> combo = combo(clave);
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        String buscado = escrito.trim().toLowerCase();

        combo.removeAllItems();
        for (Opciones o : origenes.get(clave).get()) {
            if (o.getTexto().toLowerCase().contains(buscado)) {
                combo.addItem(o);
            }
        }
        combo.setSelectedItem(null);
        editor.setText(escrito); // removeAllItems borra el texto: se vuelve a poner
        if (combo.getItemCount() > 0 && !buscado.isEmpty()) {
            combo.showPopup();
        } else {
            combo.hidePopup();
        }
    }

    /**
     * Lo elegido en un combo. En un combo buscable el usuario pudo escribir el texto en vez de elegirlo:
     * en ese caso se busca la opción que empiece por lo escrito (por ejemplo "a1" -> "a1 (20 años)").
     */
    private Opciones elegidaDe(String clave) {
        Object elegido = combo(clave).getSelectedItem();
        if (elegido instanceof Opciones) {
            return (Opciones) elegido;
        }
        if (elegido instanceof String && !((String) elegido).isBlank()) {
            String escrito = ((String) elegido).trim().toLowerCase();
            for (Opciones o : origenes.get(clave).get()) {
                String texto = o.getTexto().toLowerCase();
                if (texto.equals(escrito) || texto.startsWith(escrito + " ")) {
                    return o;
                }
            }
        }
        return null;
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