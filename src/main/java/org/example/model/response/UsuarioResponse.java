package org.example.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UsuarioResponse extends GenericResponse{

    private String nombre;

    private String apellidoPaterno;

    private String apellidoMaterno;

    private String email;

    private String password;

    private String rol;

}
