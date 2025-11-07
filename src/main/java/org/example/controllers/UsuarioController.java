package org.example.controllers;

import org.example.model.request.*;
import org.example.model.response.BuscarUserResponse;
import org.example.model.response.GenericResponse;
import org.example.model.response.UsuarioResponse;
import org.example.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors; // Importante para la validación manual
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid; // Necesario para disparar la validación

import lombok.extern.slf4j.Slf4j; // Necesario si quieres usar log.warn

@Slf4j
@RestController
@RequestMapping("/usuarios") // Usamos la ruta base que se ve en la imagen
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ValidatorCampos validacionResponse; // Inyectamos la clase de manejo de errores

    // ------------------- 1. Eliminar Usuario (DELETE LÓGICO) -------------------
    @PostMapping(value = "/eliminar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GenericResponse> eliminarUser(
            @Valid @RequestBody EliminarUserRequest request,
            Errors errors // Capturamos los errores de validación de Jakarta
    ) {
        // Validación manual de errores (replicando la estructura de la imagen)
        if (errors != null && errors.hasErrors()) {
            log.warn("Errores en la solicitud (Eliminar): {}", errors.getAllErrors());
            return new ResponseEntity<>(
                    validacionResponse.dtoValidation(errors).getBody(), // Usamos el método de tu ValidatorCampos
                    HttpStatus.BAD_REQUEST
            );
        }

        // Llama al servicio (el servicio ya retorna GenericResponse)
        GenericResponse response = usuarioService.eliminarUser(request);

        // Manejo de la respuesta del servicio
        HttpStatus status = response.getCodigo() == 0 ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(response, status);
    }

    // ------------------- 2. Registrar Usuario (CREATE) -------------------
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> registrarUsuario(
            @Valid @RequestBody UsuarioRequest request,
            Errors errors
    ) {
        // Validación manual de errores
        if (errors != null && errors.hasErrors()) {
            log.warn("Errores en la solicitud (Registrar): {}", errors.getAllErrors());
            return new ResponseEntity<>(
                    (UsuarioResponse) validacionResponse.dtoValidation(errors).getBody(),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Llama al servicio
        UsuarioResponse response = usuarioService.registrarUsuario(request);

        // Manejo de la respuesta del servicio
        HttpStatus status = response.getCodigo() == 0 ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(response, status);
    }

    // ------------------- 3. Actualizar Usuario (UPDATE) -------------------
    @PostMapping(value = "/actualizar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @Valid @RequestBody ActualizarUserRequest request,
            Errors errors
    ) {
        // Validación manual de errores
        if (errors != null && errors.hasErrors()) {
            log.warn("Errores en la solicitud (Actualizar): {}", errors.getAllErrors());
            return new ResponseEntity<>(
                    (UsuarioResponse) validacionResponse.dtoValidation(errors).getBody(),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Llama al servicio
        UsuarioResponse response = usuarioService.actualizarUsuario(request);

        // Manejo de la respuesta del servicio
        HttpStatus status = response.getCodigo() == 0 ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(response, status);
    }

    // ------------------- 4. Buscar Usuarios (READ) -------------------
    @PostMapping(value = "/buscar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BuscarUserResponse> buscarUsuario(
            @Valid @RequestBody BuscarUserRequest request,
            Errors errors
    ) {
        // Validación manual de errores
        if (errors != null && errors.hasErrors()) {
            log.warn("Errores en la solicitud (Buscar): {}", errors.getAllErrors());
            return new ResponseEntity<>(
                    (BuscarUserResponse) validacionResponse.dtoValidation(errors).getBody(),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Llama al servicio
        BuscarUserResponse response = usuarioService.buscarUsuario(request);

        // Manejo de la respuesta del servicio
        HttpStatus status = response.getCodigo() == 0 || response.getCodigo() == 3 ? HttpStatus.OK : HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(response, status);
    }

    // ------------------- 5. Login (POST /api/v1/usuarios/login) -------------------
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GenericResponse> login(
            @Valid @RequestBody LoginRequest request,
            Errors errors // Captura los errores de validación de @NotBlank, @Email, etc.
    ) {
        // 1. Validación de Errores del DTO (usando tu ValidatorCampos)
        if (errors.hasErrors()) {
            log.warn("Errores en la solicitud (Login): {}", errors.getAllErrors());
            // Retorna la respuesta de validación (código 1 de tu GenericResponse)
            return new ResponseEntity<>(
                    validacionResponse.dtoValidation(errors).getBody(),
                    HttpStatus.BAD_REQUEST // 400
            );
        }

        // 2. Llama a la lógica de negocio
        GenericResponse response = usuarioService.login(request);

        // 3. Manejo de la Respuesta del Servicio
        // Código 0 = Éxito (200 OK)
        // Código 2 o 3 = Fallo (Credenciales Inválidas o Error Interno) (400 Bad Request)
        HttpStatus status = response.getCodigo() == 0 ? HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return new ResponseEntity<>(response, status);
    }
}