package org.example.model.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.entity.Usuario;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class BuscarUserResponse extends GenericResponse {
    private List<UsuarioResponse> usuarios;
    private int totalPaginas;
    private long totalElementos;
}
