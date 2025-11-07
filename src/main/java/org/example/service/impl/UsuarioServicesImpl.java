package org.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.Usuario;
import org.example.model.request.*;
import org.example.model.response.BuscarUserResponse;
import org.example.model.response.GenericResponse;
import org.example.model.response.UsuarioResponse;
import org.example.repository.UsuarioRepository;
import org.example.service.UsuarioService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class UsuarioServicesImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // --- Implementación de Login ---
    @Override
    public GenericResponse login(LoginRequest request) {
        GenericResponse response = new GenericResponse();

        try {
            // 1. Buscar usuario por Email
            Optional<Usuario> userOptional = usuarioRepository.findByEmail(request.getEmail());

            if (userOptional.isEmpty()) {
                // El usuario no existe
                response.setCodigo(2);
                response.setMensaje("Credenciales inválidas: Correo no registrado.");
                return response;
            }

            Usuario usuario = userOptional.get();

            // 2. Desencriptar la contraseña almacenada (la que está en Base64)
            String storedPasswordEncrypted = usuario.getPassword();
            String storedPasswordDecrypted = decrypt(storedPasswordEncrypted); // Llama a tu función de desencriptación

            // Verificación de si la desencriptación falló (si tu método decrypt devuelve un error conocido)
            if (storedPasswordDecrypted == null || storedPasswordDecrypted.contains("Error")) {
                log.error("Fallo al descifrar la contraseña del usuario: {}", usuario.getEmail());
                response.setCodigo(3);
                response.setMensaje("Error interno de autenticación.");
                return response;
            }

            // 3. Comparar la contraseña del Request (texto plano) con la Desencriptada (texto plano)
            if (request.getPassword().equals(storedPasswordDecrypted)) {
                // ✅ ÉXITO: Login Correcto.
                response.setCodigo(0);
                response.setMensaje("Login exitoso. Usuario validado.");
                // Aquí es donde típicamente guardarías un estado, generarías un PIN o un JWT
            } else {
                // ❌ FALLO: Contraseña incorrecta
                response.setCodigo(2);
                response.setMensaje("Credenciales inválidas: Contraseña incorrecta.");
            }

        } catch (Exception e) {
            log.error("Error inesperado en el proceso de login: {}", e.getMessage(), e);
            response.setCodigo(3);
            response.setMensaje("Error interno del servidor durante el login.");
        }
        return response;
    }

    // --- Registrar usuario (POST) ---
    @Override
    public UsuarioResponse registrarUsuario(UsuarioRequest request) {
        UsuarioResponse usuarioResponse = new UsuarioResponse();
        try{
            boolean isUserExist = false;
            isUserExist = usuarioRepository.existsByEmail(request.getEmail());
            if (isUserExist) {
                usuarioResponse.setCodigo(2);
                usuarioResponse.setMensaje("El usuario ya existe");
            } else {
                Usuario usuario = new Usuario();
                String encryptedPassword = encrypt(request.getPassword());
                usuario.setEmail(request.getEmail());
                BeanUtils.copyProperties(request,usuario);
                usuario.setPassword(encryptedPassword);
                usuarioRepository.save(usuario);
                usuarioResponse.setCodigo(0);
                usuarioResponse.setMensaje("Usuario creado exitosamente.");
            }
        } catch (Exception e){
            log.error("Ha ocurrido un error al agregar usuarios:{}",e.getMessage());
            usuarioResponse.setCodigo(3);
            usuarioResponse.setMensaje("Error al agregar ususarios");
        }

        return usuarioResponse;
    }

    // --- Encryptar Contraseña---
    private String encrypt(String strToEncrypt) {
        try {
            String secretKey1 = "5TpM3x2021paL~nX!D.^$";
            String salt = "S4l7202157pm3x<bbX&";
            byte[] iv = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            IvParameterSpec ivspec1 = new IvParameterSpec(iv);
            if(strToEncrypt == null || strToEncrypt.isEmpty()){
                log.error("Error al cifrar: la cadena está vacía o es nula.");
                return "Error al cifrar cadena"; // O lanzar una excepción
            }

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(secretKey1.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec1);
            return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            log.error("Error al cifrar la contraseña: {}", e.getMessage(), e);
            // Considera lanzar una excepción aquí en lugar de devolver null o un String
            return null;
        }
    }

    private String decrypt(String strToDecrypt) {
        try {
            String secretKey1 = "5TpM3x2021paL~nX!D.^$"; // Mismas claves que usaste en encrypt
            String salt = "S4l7202157pm3x<bbX&";
            byte[] iv = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            IvParameterSpec ivspec1 = new IvParameterSpec(iv);

            if(strToDecrypt == null || strToDecrypt.isEmpty()){
                log.error("Error al descifrar: la cadena está vacía o es nula.");
                return "Error al descifrar cadena";
            }

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(secretKey1.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec1);

            return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Error al descifrar la contraseña: {}", e.getMessage(), e);
            return "Error al descifrar";
        }
    }

    // --- Actualizar Usuario (UPDATE) ---
    @Override
    public UsuarioResponse actualizarUsuario(ActualizarUserRequest request){
        UsuarioResponse usuarioResponse = new UsuarioResponse();
        try{
            boolean isEmail=false;
            isEmail=usuarioRepository.existsByEmail(request.getNuevoEmail());
            if (isEmail) {
                usuarioResponse.setCodigo(2);
                usuarioResponse.setMensaje("El usuario con ese correo ya existe ->"+request.getNuevoEmail());
                return usuarioResponse;
            }

            Optional<Usuario> user = usuarioRepository.findByEmail(request.getEmail());
            if (user.isPresent()) {
                Usuario userOptional = user.get();
                userOptional.setPassword(request.getPassword()!=null && !request.getPassword().isEmpty()?request.getPassword():userOptional.getPassword());
                userOptional.setNombre(request.getNombre()!=null?request.getNombre():userOptional.getNombre());
                userOptional.setEmail(request.getNuevoEmail()!=null?request.getNuevoEmail():userOptional.getEmail());
                userOptional.setRol(request.getRol()!=null?request.getRol():userOptional.getRol());
                userOptional.setApellidoPaterno(request.getApellidoPaterno()!=null?request.getApellidoPaterno():userOptional.getApellidoPaterno());
                userOptional.setApellidoMaterno(request.getApellidoMaterno()!=null?request.getApellidoMaterno():userOptional.getApellidoMaterno());
                usuarioRepository.save(userOptional);
                usuarioResponse.setMensaje("Usuario Actualizado correctamente");
                usuarioResponse.setCodigo(0);
            } else {
                usuarioResponse.setCodigo(2);
                usuarioResponse.setMensaje("El usuario no existe");
            }
        } catch (Exception e){
            usuarioResponse.setCodigo(3);
            usuarioResponse.setMensaje("Error al actualizar ususarios");
            log.error("Ha ocurrido un error al actualizar usuarios:{}",e.getMessage());
        }
        return usuarioResponse;
    }

    // --- Buscar Usuarios ---
    @Override
    public BuscarUserResponse buscarUsuario(BuscarUserRequest request) {
        BuscarUserResponse busquedaResponse = new BuscarUserResponse();

        try {
            Pageable pageable = PageRequest.of(
                    Math.toIntExact(request.getPagina()),
                    request.getTamanoPagina()
            );
            Page<Usuario> usuarios = usuarioRepository.findByNombreContainingIgnoreCase(
                    request.getNombre(), pageable
            );

            if (usuarios.isEmpty()) {

                busquedaResponse.setMensaje("No existe información del usuario");
                busquedaResponse.setCodigo(3);
                return busquedaResponse;
            }

            // Convertimos los usuarios de entidad a DTO (usando getContent())
            List<UsuarioResponse> usuarioResponses = usuarios.getContent().stream().map(usuario -> {
                UsuarioResponse dto = new UsuarioResponse();
                String desencriptar = decrypt(usuario.getPassword());
                dto.setPassword(desencriptar);
                dto.setNombre(usuario.getNombre());
                dto.setRol(usuario.getRol());
                dto.setApellidoMaterno(usuario.getApellidoMaterno());
                dto.setApellidoPaterno(usuario.getApellidoPaterno());
                dto.setEmail(usuario.getEmail());
                dto.setCodigo(0);
                dto.setMensaje("Usuario encontrado.");
                return dto;
            }).toList();
            //Llenamos la respuesta
            busquedaResponse.setUsuarios(usuarioResponses);
            busquedaResponse.setTotalPaginas(usuarios.getTotalPages());
            busquedaResponse.setTotalElementos(usuarios.getTotalElements());
            busquedaResponse.setMensaje("Usuarios encontrados correctamente");
            busquedaResponse.setCodigo(0);
        } catch (Exception e){
            log.error("Ha ocurrido un error al buscar usuarios a causa de :{}",e.getMessage());
            busquedaResponse.setCodigo(3);
            busquedaResponse.setMensaje("Error al buscar usuarios");
        }
        return busquedaResponse;
    }

    @Override
    public GenericResponse eliminarUser(EliminarUserRequest eliminarUserRequest) {
        GenericResponse genericResponse = new GenericResponse();
        try{
            Optional<Usuario> usuario = usuarioRepository.findByEmail(eliminarUserRequest.getEmail());
            if (usuario.isPresent()) {
                Usuario usuarioEliminar = usuario.get();
                usuarioRepository.delete(usuarioEliminar);
                genericResponse.setCodigo(0);
                genericResponse.setMensaje("Usuario eliminado con exito");
                return genericResponse;
            }else {
                genericResponse.setCodigo(1);
                genericResponse.setMensaje("El usuario no existe");
                return genericResponse;
            }
        } catch (Exception e) {
            genericResponse.setCodigo(1);
            genericResponse.setMensaje("Error al eliminar usuario");
            log.error("Error al eliminar usuario, a causa de :{}", e);
            return genericResponse;
        }
    }
}
