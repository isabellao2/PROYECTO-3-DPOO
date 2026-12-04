package Interfaz;

import java.awt.Component;
import javax.swing.JOptionPane;

public class ventanaAvisos {
	private ventanaAvisos() {
    }
	// metodo para confirmar una accion, util en las sugerencias y solicitudes 
	public static boolean confirmar(Component padre, String pregunta) {
        return JOptionPane.showConfirmDialog(padre, pregunta, "Confirma", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
	// mensaje de informcion sobre algo que ya hizo el sistema 
	public static void informativo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Ya Listo", JOptionPane.INFORMATION_MESSAGE);
    }
	// mensjae de un error en el sistema o en una accion
	public static void error(Component padre, Throwable causa) {
        String mensaje = causa.getMessage();
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "Ocurrió un error en el sistema (" + causa.getClass().getSimpleName() + ").";
        }
        error(padre, mensaje);
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo realizar tu solicitud", JOptionPane.ERROR_MESSAGE);
    }

}
