package org.example.model.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UsuarioRequest {
    private String nombre;

    private String apellidoPaterno;

    private String apellidoMaterno;

    private String email;

    private String password;

    private String rol;
}
