package usuarios;

import excepciones.ClubException;

public class Estudiante extends Usuario {

    private final String carnet;

    public Estudiante(String login, String contraseña, String carnet) throws ClubException {
        super(login, contraseña);
        if (carnet == null || carnet.isBlank()) {
            throw new ClubException("El estudiante necesita un código estudiantil.");
        }
        this.carnet = carnet.trim();
    }

    public String getCarnet() {
        return carnet;
    }
}

