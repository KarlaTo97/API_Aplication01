package org.example.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data // Anotación de Lombok para getters, setters, etc.
public class LoginRequest {

    // Se requiere un formato de email válido
    private String email;

    // Se requiere que la contraseña no esté vacía
    private String password;

    // NOTA: Para el login, la contraseña viaja en texto plano.
    // El backend es quien la compara con el valor desencriptado de la DB.

}
