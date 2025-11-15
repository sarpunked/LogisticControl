package backend.noche._k8.gateway.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

/**
 * Controlador que agrega las definiciones OpenAPI de los microservicios
 * de logística, flota y costos, y las expone como un único documento.
 *
 * Útil para:
 *  - Tener una visión unificada del backend.
 *  - Mostrar un solo Swagger UI (el del gateway) para todo el sistema.
 */
@RestController
public class AggregatedOpenApiController {

    private final WebClient webClient;

    // URLs de los endpoints OpenAPI de cada microservicio.
    // Las podés parametrizar en application.yml si querés.
    private final String logisticaApiDocsUrl;
    private final String flotaApiDocsUrl;
    private final String costosApiDocsUrl;

    public AggregatedOpenApiController(
            WebClient.Builder webClientBuilder,
            @Value("${services.logistica.api-docs-url:http://logistica-service:8083/v3/api-docs}") String logisticaApiDocsUrl,
            @Value("${services.flota.api-docs-url:http://flota-service:8082/v3/api-docs}") String flotaApiDocsUrl,
            @Value("${services.costos.api-docs-url:http://costo-service:8081/v3/api-docs}") String costosApiDocsUrl
    ) {
        this.webClient = webClientBuilder.build();
        this.logisticaApiDocsUrl = logisticaApiDocsUrl;
        this.flotaApiDocsUrl = flotaApiDocsUrl;
        this.costosApiDocsUrl = costosApiDocsUrl;
    }

    /**
     * Devuelve un documento OpenAPI 3.0 combinado con:
     *  - paths de logística (prefijo /api/logistica)
     *  - paths de flota (prefijo /api/flota)
     *  - paths de costos (prefijo /api/costos)
     */
    @GetMapping(value = "/v3/api-docs/aggregate", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> getAggregatedApiDocs() {

        Mono<Map<String, Object>> logisticaDocs = fetchApiDocs(logisticaApiDocsUrl);
        Mono<Map<String, Object>> flotaDocs     = fetchApiDocs(flotaApiDocsUrl);
        Mono<Map<String, Object>> costosDocs    = fetchApiDocs(costosApiDocsUrl);

        return Mono.zip(logisticaDocs, flotaDocs, costosDocs)
                .map(tuple -> {
                    Map<String, Object> aggregated = new HashMap<>();

                    Map<String, Object> logistica = tuple.getT1();
                    Map<String, Object> flota     = tuple.getT2();
                    Map<String, Object> costos    = tuple.getT3();

                    // Versión OpenAPI
                    aggregated.put("openapi", "3.0.1");

                    // Info principal
                    aggregated.put("info", buildInfo());

                    // Paths combinados
                    Map<String, Object> allPaths = new HashMap<>();
                    mergePathsWithPrefix(allPaths, logistica, "/api/logistica");
                    mergePathsWithPrefix(allPaths, flota,     "/api/flota");
                    mergePathsWithPrefix(allPaths, costos,    "/api/costos");
                    aggregated.put("paths", allPaths);

                    // Components combinados (schemas + securitySchemes)
                    aggregated.put("components", buildComponents(logistica, flota, costos));

                    // Seguridad global: todos los endpoints requieren bearer-jwt
                    aggregated.put("security", buildGlobalSecurityRequirement());

                    return aggregated;
                });
    }

    // ==========================
    // Helpers privados
    // ==========================

    @SuppressWarnings("unchecked")
    private Mono<Map<String, Object>> fetchApiDocs(String url) {
        return webClient.get()
                .uri(url)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Map.class)
                .map(map -> (Map<String, Object>) map)
                // Si algún servicio falla, devolvemos un mapa vacío para no romper todo el agregado
                .onErrorResume(ex -> {
                    Map<String, Object> empty = new HashMap<>();
                    return Mono.just(empty);
                });
    }

    private Map<String, Object> buildInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("title", "TPI Backend - API Gateway (Logística, Flota y Costos)");
        info.put("description",
                "Documento OpenAPI agregado que combina las APIs de logística, flota y costos " +
                "a través del API Gateway con autenticación JWT (Keycloak).");
        info.put("version", "1.0.0");
        return info;
    }

    @SuppressWarnings("unchecked")
    private void mergePathsWithPrefix(Map<String, Object> allPaths,
                                      Map<String, Object> serviceDocs,
                                      String prefix) {

        if (serviceDocs == null || !serviceDocs.containsKey("paths")) {
            return;
        }

        Object pathsObj = serviceDocs.get("paths");
        if (!(pathsObj instanceof Map<?, ?> paths)) {
            return;
        }

        paths.forEach((rawPath, value) -> {
            if (!(rawPath instanceof String path)) {
                return;
            }

            // Normalizamos el path:
            // - si viene como "/api/xxx" lo transformamos en "/api/<prefix>/xxx"
            //   Ej: "/api/pedidos" -> "/api/logistica/pedidos"
            String newPath = path;
            if (path.startsWith("/api/")) {
                newPath = path.replaceFirst("/api", prefix);
            } else {
                // Si por algún motivo no empieza con /api, igual le agregamos el prefijo
                if (!path.startsWith(prefix)) {
                    newPath = prefix + path;
                }
            }

            allPaths.put(newPath, value);
        });
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildComponents(Map<String, Object>... docs) {
        Map<String, Object> components = new HashMap<>();
        Map<String, Object> schemas = new HashMap<>();

        // Mezclamos los schemas de cada servicio
        for (Map<String, Object> doc : docs) {
            if (doc == null || !doc.containsKey("components")) continue;

            Object componentsObj = doc.get("components");
            if (!(componentsObj instanceof Map<?, ?> compMap)) continue;

            Object schemasObj = compMap.get("schemas");
            if (schemasObj instanceof Map<?, ?> serviceSchemas) {
                // putAll pisa keys duplicadas; en un TP suele ser aceptable
                serviceSchemas.forEach((k, v) -> schemas.put(String.valueOf(k), v));
            }
        }

        components.put("schemas", schemas);
        components.put("securitySchemes", buildSecuritySchemes());
        return components;
    }

    private Map<String, Object> buildSecuritySchemes() {
        Map<String, Object> securitySchemes = new HashMap<>();
        Map<String, Object> bearerAuth = new HashMap<>();

        bearerAuth.put("type", "http");
        bearerAuth.put("scheme", "bearer");
        bearerAuth.put("bearerFormat", "JWT");
        bearerAuth.put("description", "Ingrese el token JWT obtenido de Keycloak (formato: Bearer <token>).");

        securitySchemes.put("bearer-jwt", bearerAuth);
        return securitySchemes;
    }

    private List<Map<String, Object>> buildGlobalSecurityRequirement() {
        Map<String, Object> securityRequirement = new HashMap<>();
        // Lista vacía de scopes -> aplica a todo el esquema bearer-jwt
        securityRequirement.put("bearer-jwt", List.of());
        return List.of(securityRequirement);
    }
}
