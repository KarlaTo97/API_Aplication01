package org.example.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
@Data
public class ActualizarUserRequest {
    @NotEmpty(message = "El nombre no puede estar vacio")
    @NonNull
    private String nombre;
    @NotEmpty(message = "El apellido paterno no puede estar vacio")
    @NonNull
    private String apellidoPaterno;
    @NotEmpty(message = "El apellido materno no puede estar vacio")
    @NonNull
    private String apellidoMaterno;
    @Email
    private String nuevoEmail;
    @Email
    private String email;

    @NotBlank(message = "La contraseña no puede estar vacia")
    @Pattern(
            regexp = "^[A-Za-z0-9+/=]{8,}$",
            message = "La contraseña debe tener por lo menos 8 caracteres y solo puede contener letras (A-Z, a-z)"
    )
    private String password;
    @NotEmpty
    @NonNull
    @Pattern(regexp = "^[12]$", message = "El campo tipoUsuario  solo puede ser 1 0 2")
    private String rol;
}
