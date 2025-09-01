package com.barberapp.config;

import com.barberapp.entity.Rol;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);

        // Rutas públicas que no requieren autenticación
        if (isPublicPath(uri)) {
            return true;
        }

        // Verificar si el usuario está autenticado
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect("/login?error=not_authenticated");
            return false;
        }

        // Verificar permisos según la ruta
        String rolUsuario = (String) session.getAttribute("usuarioRol");

        if (uri.startsWith("/barbero/")) {
            // Solo barberos pueden acceder a rutas de barbero
            if (!"BARBERO".equals(rolUsuario)) {
                response.sendRedirect("/cliente/dashboard?error=access_denied");
                return false;
            }
        } else if (uri.startsWith("/cliente/")) {
            // Solo clientes pueden acceder a rutas de cliente
            if (!"CLIENTE".equals(rolUsuario)) {
                response.sendRedirect("/barbero/dashboard?error=access_denied");
                return false;
            }
        }

        return true;
    }

    /**
     * Verifica si la ruta es pública (no requiere autenticación)
     */
    private boolean isPublicPath(String uri) {
        return uri.equals("/") ||
                uri.equals("/login") ||
                uri.equals("/registro") ||
                uri.startsWith("/css/") ||
                uri.startsWith("/js/") ||
                uri.startsWith("/img/") ||
                uri.startsWith("/static/") ||
                uri.equals("/favicon.ico") ||
                uri.equals("/logout");
    }
}