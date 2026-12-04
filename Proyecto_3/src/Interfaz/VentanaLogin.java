package Interfaz;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.Socio;
import Usuarios.Usuario;

// esta es la pantalla para el inicio de sesion, da los campos de usuario y contraseña 
public class VentanaLogin extends JFrame {

    private static final long serialVersionUID = 1L;
    //define la cantidad maxima de veces que se pueden mandar datos en los campos
    private static final int MAX_INTENTOS = 3;

    private final Sesion sesion;
    private final JTextField login = new JTextField(18);
    private final JPasswordField contrasena = new JPasswordField(18);
    private int intentos;

    public VentanaLogin(Sesion sesion) {
        super("Club Deportivo Séneca - Iniciar sesión");
        this.sesion = sesion;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("Club Deportivo Séneca");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        JButton entrar = new JButton("Ingresar");
        entrar.addActionListener(e -> ingresar());
        getRootPane().setDefaultButton(entrar);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        panel.add(titulo, c);
        c.gridwidth = 1;
        c.gridy = 1;
        panel.add(new JLabel("Login:"), c);
        c.gridx = 1;
        panel.add(login, c);
        c.gridx = 0;
        c.gridy = 2;
        panel.add(new JLabel("Contraseña:"), c);
        c.gridx = 1;
        panel.add(contrasena, c);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        panel.add(entrar, c);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        String l = login.getText().trim();
        String clave = new String(contrasena.getPassword());
        if (l.isEmpty() || clave.isEmpty()) {
            Avisos.error(this, "Escribe tu login y tu contraseña.");
            return;
        }
        Usuario u = sesion.getClub().autenticar(l, clave);
        if (u == null) {
            intentos++;
            contrasena.setText("");
            if (intentos >= MAX_INTENTOS) {
                Avisos.error(this, "Demasiados intentos fallidos. Intenta de nuevo más tarde.");
                dispose();
                System.exit(0);
            }
            Avisos.error(this, "Login o contraseña incorrectos. Te quedan " + (MAX_INTENTOS - intentos) + " intento(s).");
            return;
        }
        if (u instanceof Administrador) {
            new VentanaAdministrador(sesion, (Administrador) u);
        } else if (u instanceof Socio) {
            new VentanaSocio(sesion, (Socio) u);
        } else if (u instanceof Empleado) {
            new VentanaEmpleado(sesion, (Empleadoo) u);
        else {
            ventanaAvisos.error(this, "Tipo de usuario no reconocido.");
        }}