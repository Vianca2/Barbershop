package com.barberapp.controller;

import com.barberapp.entity.Cita;
import com.barberapp.entity.Usuario;
import com.barberapp.service.CitaService;
import com.barberapp.service.UsuarioService;
import com.barberapp.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ImageService imageService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        Usuario cliente = usuarioService.buscarPorId(usuarioId);

        model.addAttribute("cliente", cliente);
        model.addAttribute("citas", citaService.obtenerCitasCliente(cliente));
        return "cliente/dashboard";
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        Usuario cliente = usuarioService.buscarPorId(usuarioId);
        model.addAttribute("cliente", cliente);
        return "cliente/perfil";
    }

    @GetMapping("/nueva-cita")
    public String nuevaCita(Model model) {
        model.addAttribute("cita", new Cita());
        return "cliente/nueva-cita";
    }

    @PostMapping("/agendar")
    public String agendarCita(@RequestParam String fechaHora,
                              @RequestParam String tipoCorte,
                              @RequestParam String descripcion,
                              HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        Usuario cliente = usuarioService.buscarPorId(usuarioId);

        LocalDateTime fecha = LocalDateTime.parse(fechaHora,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        Cita cita = new Cita(cliente, fecha, tipoCorte, descripcion);
        citaService.agendarCita(cita);

        return "redirect:/cliente/dashboard";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelarCita(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return "redirect:/cliente/dashboard";
    }

    // Endpoints para manejo de fotos de perfil
    @PostMapping("/subir-foto")
    public String subirFoto(@RequestParam("foto") MultipartFile archivo,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        if (archivo.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Por favor selecciona una imagen");
            return "redirect:/cliente/perfil";
        }

        try {
            boolean exito = usuarioService.actualizarFotoPerfil(usuarioId, archivo);

            if (exito) {
                redirectAttributes.addFlashAttribute("success", "Foto de perfil actualizada correctamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Error al subir la foto");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al procesar la imagen: " + e.getMessage());
        }

        return "redirect:/cliente/perfil";
    }

    @GetMapping("/foto-perfil")
    @ResponseBody
    public ResponseEntity<byte[]> obtenerFotoPerfil(HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        byte[] foto = usuarioService.obtenerFotoPerfil(usuarioId);

        if (foto != null) {
            String mimeType = imageService.getImageMimeType(foto);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            return new ResponseEntity<>(foto, headers, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/eliminar-foto")
    public String eliminarFoto(HttpSession session, RedirectAttributes redirectAttributes) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");

        boolean exito = usuarioService.eliminarFotoPerfil(usuarioId);

        if (exito) {
            redirectAttributes.addFlashAttribute("success", "Foto de perfil eliminada correctamente");
        } else {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la foto");
        }

        return "redirect:/cliente/perfil";
    }
}