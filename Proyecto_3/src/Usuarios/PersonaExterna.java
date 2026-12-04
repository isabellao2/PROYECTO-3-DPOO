package Usuarios;

import Excepciones.ClubException;

public class PersonaExterna extends Usuario {

    private final String contacto;

    public PersonaExterna(String login, String contraseña, String contacto) throws ClubException {
        super(login, contraseña);
        if (contacto == null || contacto.isBlank()) {
            throw new ClubException("La persona externa necesita un dato de contacto (correo o teléfono).");
        }
        this.contacto = contacto.trim();
    }

    public String getContacto() {
        return contacto;
    }
}
