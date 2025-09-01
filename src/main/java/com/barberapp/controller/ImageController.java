package com.barberapp.controller;

import com.barberapp.service.ImageService;
import com.barberapp.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/images")
public class ImageController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ImageService imageService;

    // ✅ Endpoint genérico para obtener la foto de cualquier usuario (cliente/barbero)
    @GetMapping("/usuario/{usuarioId}")
    @ResponseBody
    public ResponseEntity<byte[]> obtenerFotoUsuario(@PathVariable Long usuarioId) {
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
