package backend.noche._k8.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el API Gateway.
 *
 * - Define el esquema de autenticación (Bearer JWT con Keycloak).
 * - Expone la documentación sólo de los endpoints que pasan por el gateway (/api/**).
 * - Agrega metadata útil para el TP y para debugging.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    /**
     * Bean principal de OpenAPI.
     * Se configura:
     * - Info (título, versión, contacto, licencia).
     * - Security (Bearer JWT).
     * - Servers (por defecto localhost:8080).
     */
    @Bean
    public OpenAPI apiGatewayOpenAPI(
            @Value("${spring.application.name:api-gateway}") String applicationName
    ) {
        return new OpenAPI()
            .info(buildInfo(applicationName))
            .servers(buildServers())
            .externalDocs(buildExternalDocs())
            .components(buildComponents())
            .addSecurityItem(buildSecurityRequirement());
    }

    /**
     * Agrupa los endpoints del gateway bajo el grupo "gateway".
     * Esto hace que en Swagger UI puedas filtrar fácilmente por este grupo.
     */
    @Bean
    public GroupedOpenApi gatewayApi() {
        return GroupedOpenApi.builder()
            .group("gateway")
            // Documentar sólo las rutas que exponen APIs de negocio
            .pathsToMatch("/api/**")
            // Si tuvieras algún endpoint interno que no quieres documentar, lo excluís acá
            .pathsToExclude("/actuator/**", "/fallback/**")
            .build();
    }

    // ======================
    // Builders privados
    // ======================

    private Info buildInfo(String applicationName) {
        return new Info()
            .title("API Gateway - Sistema de Logística de Contenedores")
            .description("""
                API Gateway del Trabajo Práctico Integrador de Java.
                
                Este gateway centraliza el acceso a los microservicios de logística, flota y costos,
                aplicando autenticación y autorización mediante Keycloak (JWT Bearer).
                """)
            .version("v1.0.0")
            .contact(new Contact()
                .name("Equipo de Desarrollo")
                .email("equipo.logistica@utn.edu.ar"))
            .license(new License()
                .name("Uso académico")
                .url("https://www.utn.edu.ar/"));
    }

    private List<Server> buildServers() {
        // Podés agregar servidores adicionales (por ejemplo, entorno de pruebas)
        Server local = new Server()
            .url("http://localhost:8080")
            .description("Entorno local - API Gateway");

        return List.of(local);
    }

    private ExternalDocumentation buildExternalDocs() {
        return new ExternalDocumentation()
            .description("Documentación adicional del Trabajo Práctico")
            .url("https://drive.google.com"); // Cambiá por el link real si querés
    }

    private Components buildComponents() {
        return new Components()
            .addSecuritySchemes(SECURITY_SCHEME_NAME, bearerSecurityScheme());
    }

    private SecurityScheme bearerSecurityScheme() {
        // Esquema estándar para JWT Bearer (Keycloak)
        return new SecurityScheme()
            .name(SECURITY_SCHEME_NAME)
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("""
                Autorización basada en JWT emitidos por Keycloak.
                
                - Obtén el token mediante el flujo configurado en Keycloak.
                - En Swagger, hacé click en "Authorize" y pegá: "Bearer <tu_token>".
                """);
    }

    private SecurityRequirement buildSecurityRequirement() {
        // Indica que, por defecto, todos los endpoints usan este esquema de seguridad,
        // salvo que el controller/método diga lo contrario.
        return new SecurityRequirement().addList(SECURITY_SCHEME_NAME);
    }
}