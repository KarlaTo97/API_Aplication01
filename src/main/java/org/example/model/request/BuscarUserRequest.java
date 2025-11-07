package org.example.model.request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Data
public class BuscarUserRequest {
    private String nombre;
    private Long pagina;

    @NotNull(message = "El tamaño de página no puede ser nulo")
    @Min(value = 1, message = "El tamaño de pagina debe ser mayor o igual a 1")
    private Integer tamanoPagina;
}
