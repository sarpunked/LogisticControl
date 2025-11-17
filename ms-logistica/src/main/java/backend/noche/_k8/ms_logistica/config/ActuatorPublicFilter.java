package backend.noche._k8.ms_logistica.config;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro que permite acceso público a /actuator/** sin requerir autenticación JWT.
 * Se ejecuta ANTES que Spring Security valide el token.
 */
public class ActuatorPublicFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        
        // Si es una solicitud a /actuator, responder directamente sin validar JWT
        if (requestPath.startsWith("/actuator")) {
            response.setStatus(200);
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"UP\"}");
            response.getWriter().flush();
            return;
        }
        
        // Para todas las demás rutas, continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
