package com.barberapp.controller;

import com.barberapp.entity.Usuario;
import com.barberapp.entity.Rol;
import com.barberapp.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/")
    public String inicio() {
        return "login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", Rol.values()); // Enviar todos los roles disponibles
        return "registro";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session, Model model) {
        try {
            Usuario usuario = usuarioService.autenticar(email, password);
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioRol", usuario.getRol().name());
            session.setAttribute("usuarioNombre", usuario.getNombre()); // Útil para mostrar en la interfaz

            // Redirección basada en el rol
            if (usuario.getRol() == Rol.BARBERO) {
                return "redirect:/barbero/dashboard";
            } else {
                return "redirect:/cliente/dashboard";
            }

        } catch (Exception e) {
            model.addAttribute("error", "Credenciales incorrectas");
            return "login";
        }
    }

    @PostMapping("/registro")
    public String procesarRegistro(@ModelAttribute Usuario usuario,
                                   @RequestParam String rolSeleccionado,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            // Validaciones básicas
            if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
                throw new Exception("El nombre es obligatorio");
            }

            if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
                throw new Exception("El email es obligatorio");
            }

            if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
                throw new Exception("La contraseña es obligatoria");
            }

            if (usuario.getPassword().length() < 6) {
                throw new Exception("La contraseña debe tener al menos 6 caracteres");
            }

            // Asignar el rol seleccionado
            if (rolSeleccionado != null && !rolSeleccionado.isEmpty()) {
                usuario.setRol(Rol.valueOf(rolSeleccionado.toUpperCase()));
            } else {
                usuario.setRol(Rol.CLIENTE); // Por defecto cliente si no se especifica
            }

            // Registrar usuario
            usuarioService.registrar(usuario);

            // Mensaje de éxito personalizado según el rol
            String mensajeExito = usuario.getRol() == Rol.BARBERO ?
                    "Registro exitoso como Barbero. Ya puedes gestionar las citas." :
                    "Registro exitoso como Cliente. Ya puedes agendar tus citas.";

            redirectAttributes.addFlashAttribute("exito", mensajeExito);
            return "redirect:/login";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("usuario", usuario);
            model.addAttribute("roles", Rol.values());
            model.addAttribute("rolSeleccionado", rolSeleccionado); // Mantener selección
            return "registro";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }

    // Endpoint útil para verificar rol en el frontend
    @GetMapping("/api/usuario/info")
    @ResponseBody
    public String obtenerInfoUsuario(HttpSession session) {
        String rol = (String) session.getAttribute("usuarioRol");
        String nombre = (String) session.getAttribute("usuarioNombre");

        if (rol != null && nombre != null) {
            return String.format("{\"rol\":\"%s\",\"nombre\":\"%s\"}", rol, nombre);
        }

        return "{\"error\":\"No autenticado\"}";
    }
}