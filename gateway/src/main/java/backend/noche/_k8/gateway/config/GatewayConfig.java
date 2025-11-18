package backend.noche._k8.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de rutas del Gateway usando código Java en lugar de YAML.
 * Esto evita problemas de parsing en la configuración YAML.
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
            // Ruta para Logística
            .route("logistica-service", r -> r
                .path("/api/logistica/**")
                .filters(f -> f.stripPrefix(2))  // Quita /api/logistica
                .uri("http://ms-logistica:8083")
            )
            // Ruta para Flota
            .route("flota-service", r -> r
                .path("/api/flota/**")
                .filters(f -> f.stripPrefix(2))  // Quita /api/flota
                .uri("http://ms-flota:8082")
            )
            // Ruta para Costos
            .route("costo-service", r -> r
                .path("/api/costos/**")
                .filters(f -> f.stripPrefix(2))  // Quita /api/costos
                .uri("http://ms-costos:8081")
            )
            .build();
    }
}
