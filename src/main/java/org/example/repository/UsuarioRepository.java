package org.example.repository;

import org.example.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Spring Data JPA creará automáticamente los métodos para buscar, guardar, borrar, etc.
    Optional <Usuario> findByEmail(String email);
    boolean existsByEmail(String email);

    Page<Usuario> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
}