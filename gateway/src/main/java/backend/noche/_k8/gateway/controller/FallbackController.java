package backend.noche._k8.gateway.controller;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

/**
 * Controlador para manejar fallbacks cuando los microservicios no están disponibles.
 *
 * Escenarios típicos:
 * - Circuit breakers del Gateway (time-out / demasiados errores).
 * - Problemas de red entre Gateway y microservicios.
 * - Microservicios caídos o en despliegue.
 *
 * La idea es devolver siempre una respuesta JSON uniforme, fácil de loguear y de mostrar en el front.
 */
@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    /**
     * Fallback para el microservicio de Logística.
     */
    @RequestMapping(value = "/logistica", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> logisticaFallback() {
        log.warn("🔶 Circuit breaker activated for Logistica service - returning fallback response");
        return buildServiceUnavailableResponse("servicio-logistica", "/fallback/logistica");
    }

    /**
     * Fallback para el microservicio de Flota.
     */
    @RequestMapping(value = "/flota", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> flotaFallback() {
        log.warn("🔶 Circuit breaker activated for Flota service - returning fallback response");
        return buildServiceUnavailableResponse("servicio-flota", "/fallback/flota");
    }

    /**
     * Fallback para el microservicio de Costos.
     */
    @RequestMapping(value = "/costos", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> costosFallback() {
        log.warn("🔶 Circuit breaker activated for Costos service - returning fallback response");
        return buildServiceUnavailableResponse("servicio-costos", "/fallback/costos");
    }

    /**
     * Fallback genérico para cualquier otro servicio no categorizado.
     */
    @RequestMapping(value = "/generic", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Map<String, Object>> genericFallback() {
        log.warn("🔶 Circuit breaker activated for unknown service - returning generic fallback response");
        return buildServiceUnavailableResponse("unknown", "/fallback/generic");
    }

    // ==========================
    // Helpers privados
    // ==========================

    /**
     * Construye una respuesta estándar de "servicio no disponible".
     *
     * @param serviceName nombre lógico del servicio caído (para logging / front)
     * @param path        path del fallback invocado (útil para trazas)
     */
    private ResponseEntity<Map<String, Object>> buildServiceUnavailableResponse(String serviceName, String path) {
        Map<String, Object> body = new HashMap<>();

        // Un ID para correlacionar logs de gateway, front, etc.
        String correlationId = UUID.randomUUID().toString();

        body.put("error", "SERVICE_UNAVAILABLE");
        body.put("message", "El servicio solicitado no está disponible temporalmente");
        body.put("service", serviceName);
        body.put("path", path);
        body.put("timestamp", OffsetDateTime.now(ZoneOffset.UTC).toString());
        body.put("correlationId", correlationId);
        body.put("suggestion", "Por favor intente nuevamente en unos minutos o contacte al soporte si el problema persiste");

        // Log más detallado con el correlationId para poder seguir la traza
        log.warn("Fallback response generated for service={} correlationId={}", serviceName, correlationId);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
