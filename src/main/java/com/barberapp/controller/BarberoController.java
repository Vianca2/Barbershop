package com.barberapp.controller;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/barbero")
public class BarberoController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ImageService imageService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        // Verificar que el usuario sea barbero
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        Usuario barbero = usuarioService.buscarPorId(usuarioId);

        if (barbero == null || !barbero.getRol().name().equals("BARBERO")) {
            return "redirect:/login";
        }

        model.addAttribute("citasPendientes", citaService.obtenerCitasPendientes());
        return "barbero/dashboard";
    }

    @PostMapping("/confirmar/{id}")
    public String confirmarCita(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            citaService.confirmarCita(id);
            redirectAttributes.addFlashAttribute("success", "Cita confirmada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al confirmar la cita");
        }
        return "redirect:/barbero/dashboard";
    }

    @PostMapping("/rechazar/{id}")
    public String rechazarCita(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            citaService.rechazarCita(id);
            redirectAttributes.addFlashAttribute("success", "Cita rechazada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al rechazar la cita");
        }
        return "redirect:/barbero/dashboard";
    }

    // Endpoint para obtener foto de perfil de cliente (para el barbero)
    @GetMapping("/cliente-foto/{usuarioId}")
    @ResponseBody
    public ResponseEntity<byte[]> obtenerFotoCliente(@PathVariable Long usuarioId) {
        byte[] foto = usuarioService.obtenerFotoPerfil(usuarioId);

        if (foto != null) {
            String mimeType = imageService.getImageMimeType(foto);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(mimeType));
            headers.setCacheControl("max-age=3600"); // Cache por 1 hora
            return new ResponseEntity<>(foto, headers, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}