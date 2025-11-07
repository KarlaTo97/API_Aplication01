package org.example.service;

import org.example.entity.Usuario;
import org.example.model.request.*;
import org.example.model.response.BuscarUserResponse;
import org.example.model.response.GenericResponse;
import org.example.model.response.UsuarioResponse; // ¡Importar Response!

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    UsuarioResponse registrarUsuario(UsuarioRequest request);

    UsuarioResponse actualizarUsuario(ActualizarUserRequest request);

    BuscarUserResponse buscarUsuario(BuscarUserRequest request);

    GenericResponse eliminarUser(EliminarUserRequest eliminarUserRequest);

    GenericResponse login(LoginRequest request);
}
