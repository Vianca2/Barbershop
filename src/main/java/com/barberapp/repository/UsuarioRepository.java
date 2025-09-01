package com.barberapp.repository;

import com.barberapp.entity.Usuario;
import com.barberapp.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Buscar usuario por email (para login)
    Optional<Usuario> findByEmail(String email);

    // Verificar si ya existe un email registrado
    boolean existsByEmail(String email);

    // Buscar todos los usuarios por rol (ej: CLIENTE o BARBERO)
    List<Usuario> findByRol(Rol rol);

    // Buscar cliente por nombre (para búsqueda rápida)
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    // Obtener la foto de perfil de un usuario específico
    Optional<Usuario> findById(Long id);
}
