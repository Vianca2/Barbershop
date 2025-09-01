package com.barberapp.service;

import com.barberapp.entity.Usuario;
import com.barberapp.entity.Rol;
import com.barberapp.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ImageService imageService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Registra un nuevo usuario con validaciones mejoradas
     */
    public Usuario registrar(Usuario usuario) throws Exception {
        // Validaciones
        validarDatosUsuario(usuario);

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new Exception("El email ya está registrado");
        }

        // Limpiar y preparar datos
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());

        // Encriptar la contraseña
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Asegurar que el rol esté definido
        if (usuario.getRol() == null) {
            usuario.setRol(Rol.CLIENTE);
        }

        return usuarioRepository.save(usuario);
    }

    /**
     * Autentica un usuario
     */
    public Usuario autenticar(String email, String password) throws Exception {
        if (email == null || email.trim().isEmpty()) {
            throw new Exception("El email es obligatorio");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new Exception("La contraseña es obligatoria");
        }

        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new Exception("Usuario no encontrado"));

        if (!passwordEncoder.matches(password, usuario.getPassword())) {
            throw new Exception("Contraseña incorrecta");
        }

        return usuario;
    }

    /**
     * Valida los datos del usuario antes del registro
     */
    private void validarDatosUsuario(Usuario usuario) throws Exception {
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre es obligatorio");
        }

        if (usuario.getNombre().trim().length() < 2) {
            throw new Exception("El nombre debe tener al menos 2 caracteres");
        }

        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            throw new Exception("El email es obligatorio");
        }

        if (!isValidEmail(usuario.getEmail())) {
            throw new Exception("El formato del email no es válido");
        }

        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            throw new Exception("La contraseña es obligatoria");
        }

        if (usuario.getPassword().length() < 6) {
            throw new Exception("La contraseña debe tener al menos 6 caracteres");
        }

        // Validar teléfono si está presente
        if (usuario.getTelefono() != null && !usuario.getTelefono().trim().isEmpty()) {
            if (!isValidPhone(usuario.getTelefono())) {
                throw new Exception("El formato del teléfono no es válido");
            }
        }
    }

    /**
     * Valida formato de email
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }

    /**
     * Valida formato de teléfono (números y algunos caracteres especiales)
     */
    private boolean isValidPhone(String phone) {
        String phoneRegex = "^[+]?[0-9\\s\\-()]+$";
        return phone.matches(phoneRegex) && phone.replaceAll("[^0-9]", "").length() >= 8;
    }

    /**
     * Cambia el rol de un usuario (útil para promociones)
     */
    public Usuario cambiarRol(Long usuarioId, Rol nuevoRol) throws Exception {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new Exception("Usuario no encontrado"));

        usuario.setRol(nuevoRol);
        return usuarioRepository.save(usuario);
    }

    /**
     * Obtiene todos los usuarios por rol
     */
    public List<Usuario> obtenerPorRol(Rol rol) {
        return usuarioRepository.findByRol(rol);
    }

    /**
     * Obtiene todos los barberos
     */
    public List<Usuario> obtenerBarberos() {
        return usuarioRepository.findByRol(Rol.BARBERO);
    }

    /**
     * Obtiene todos los clientes
     */
    public List<Usuario> obtenerClientes() {
        return usuarioRepository.findByRol(Rol.CLIENTE);
    }

    // Métodos existentes mantenidos
    public Usuario guardar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElse(null);
    }

    public boolean existeEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }

    // Método para actualizar foto de perfil
    public boolean actualizarFotoPerfil(Long usuarioId, MultipartFile archivo) {
        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();

                // Procesar la imagen
                byte[] imagenProcesada = imageService.processImage(archivo);
                usuario.setFotoPerfil(imagenProcesada);

                usuarioRepository.save(usuario);
                return true;
            }
        } catch (IOException e) {
            System.err.println("Error al procesar la imagen: " + e.getMessage());
            return false;
        }
        return false;
    }

    // Método para obtener foto de perfil
    public byte[] obtenerFotoPerfil(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent() && usuarioOpt.get().getFotoPerfil() != null) {
            return usuarioOpt.get().getFotoPerfil();
        }
        return null;
    }

    // Método para eliminar foto de perfil
    public boolean eliminarFotoPerfil(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setFotoPerfil(null);
            usuarioRepository.save(usuario);
            return true;
        }
        return false;
    }

    /**
     * Actualiza el perfil de un usuario (sin cambiar la contraseña)
     */
    public Usuario actualizarPerfil(Long usuarioId, String nombre, String telefono) throws Exception {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new Exception("Usuario no encontrado"));

        if (nombre != null && !nombre.trim().isEmpty()) {
            if (nombre.trim().length() < 2) {
                throw new Exception("El nombre debe tener al menos 2 caracteres");
            }
            usuario.setNombre(nombre.trim());
        }

        if (telefono != null && !telefono.trim().isEmpty()) {
            if (!isValidPhone(telefono)) {
                throw new Exception("El formato del teléfono no es válido");
            }
            usuario.setTelefono(telefono.trim());
        }

        return usuarioRepository.save(usuario);
    }

    /**
     * Cambia la contraseña de un usuario
     */
    public boolean cambiarPassword(Long usuarioId, String passwordActual, String nuevaPassword) {
        try {
            Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
            if (usuario == null) {
                return false;
            }

            // Verificar contraseña actual
            if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
                return false;
            }

            // Validar nueva contraseña
            if (nuevaPassword == null || nuevaPassword.length() < 6) {
                return false;
            }

            // Encriptar y guardar nueva contraseña
            usuario.setPassword(passwordEncoder.encode(nuevaPassword));
            usuarioRepository.save(usuario);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verifica si un usuario tiene permisos para una acción específica
     */
    public boolean tienePermiso(Long usuarioId, String permiso) {
        Usuario usuario = buscarPorId(usuarioId);
        return usuario != null && usuario.getRol().tienePermiso(permiso);
    }

    /**
     * Busca usuarios por nombre (útil para búsquedas)
     */
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre);
    }
}