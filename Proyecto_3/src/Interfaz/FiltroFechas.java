package Interfaz;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// filtra el rango de fechas en el que se quieren mostrar los datos 
// si se deja uno si elegir lo marca sin limite es decir hasta donde hayan datos 

public class FiltroFechas extends JPanel {
	
	// identificador que usamos para quitar el error de serializacion de Eclipse
	private static final long serialVersionUID = 1L;

    private final JTextField desde = new JTextField(9);
    private final JTextField hasta = new JTextField(9);

    public FiltroFechas(String etiquetaDesde, String etiquetaHasta) {
        add(new JLabel(etiquetaDesde + " (AAAA-MM-DD):"));
        add(desde);
        if (etiquetaHasta != null) {
            add(new JLabel(etiquetaHasta + " (AAAA-MM-DD):"));
            add(hasta);
        }
    }
    public FiltroFechas() {
        this("Desde", "Hasta");
    }

    public LocalDate getDesde() {
        return leer(desde, "desde");
    }

    public LocalDate getHasta() {
        return leer(hasta, "hasta");
    }

    private LocalDate leer(JTextField campo, String nombre) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha \"" + nombre + "\" no es válida. Usa el formato AAAA-MM-DD, "
                   );
        }
    }
}
	


