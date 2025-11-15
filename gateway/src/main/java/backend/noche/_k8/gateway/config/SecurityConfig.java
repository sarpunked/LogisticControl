package backend.noche._k8.gateway.config;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import reactor.core.publisher.Mono;

/**
 * Configuración central de seguridad del Gateway / Microservicio.
 * - Valida JWT emitidos por Keycloak.
 * - Define qué endpoints puede llamar cada rol de negocio.
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    // === Roles de negocio (tal cual en Keycloak) ===
    private static final String ROLE_CLIENTE        = "CLIENTE";
    private static final String ROLE_OPERADOR       = "OPERADOR";
    private static final String ROLE_TRANSPORTISTA  = "TRANSPORTISTA";
    // Opcional: si usás también ADMIN en el realm
    private static final String ROLE_ADMIN          = "ADMIN";

    // ClientIDs de Keycloak donde pueden venir los roles (resource_access)
    // Ajustá esto a tu configuración real de Keycloak.
    private static final List<String> KEYCLOAK_CLIENT_IDS = List.of(
            "tpi-api-gateway",
            "api-gateway",
            "servicio-logistica",
            "servicio-flota",
            "servicio-costos"
    );

    /**
     * Cadena de filtros de seguridad para apps WebFlux.
     */
    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        return http
            // API stateless con JWT, no usamos CSRF
            .csrf(ServerHttpSecurity.CsrfSpec::disable)

            .authorizeExchange(exchanges -> exchanges
                // =====================
                // Endpoints PÚBLICOS
                // =====================
                // Actuator (healthcheck)
                .pathMatchers("/actuator/**", "/actuator/health/**").permitAll()

                // Swagger / OpenAPI (dejarlos públicos facilita desarrollo; para prod puedes cambiar)
                .pathMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/webjars/**"
                ).permitAll()

                // CORS preflight
                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // =====================
                // REGLAS DE NEGOCIO
                // =====================

                // --- CLIENTE ---
                // Puede registrar un pedido de traslado de contenedor
                .pathMatchers(HttpMethod.POST, "/api/logistica/pedidos/**")
                    .hasAnyRole(ROLE_CLIENTE, ROLE_OPERADOR, ROLE_ADMIN)

                // Puede consultar el estado actual de su contenedor (seguimiento)
                .pathMatchers(HttpMethod.GET, "/api/logistica/seguimiento/**")
                    .hasAnyRole(ROLE_CLIENTE, ROLE_OPERADOR, ROLE_ADMIN)

                // Puede ver el costo y tiempo estimado de entrega
                .pathMatchers(HttpMethod.GET, "/api/costos/**")
                    .hasAnyRole(ROLE_CLIENTE, ROLE_OPERADOR, ROLE_ADMIN)

                // --- OPERADOR / ADMIN ---
                // Carga y actualiza ciudades, depósitos, tarifas, camiones y contenedores
                .pathMatchers("/api/logistica/ciudades/**",
                              "/api/logistica/depositos/**",
                              "/api/flota/camiones/**",
                              "/api/logistica/contenedores/**",
                              "/api/costos/tarifas/**")
                    .hasAnyRole(ROLE_OPERADOR, ROLE_ADMIN)

                // Asigna camiones a tramos de traslado
                .pathMatchers(HttpMethod.POST, "/api/flota/tramos/asignar/**")
                    .hasAnyRole(ROLE_OPERADOR, ROLE_ADMIN)

                // Modifica parámetros de tarifación
                .pathMatchers(HttpMethod.POST, "/api/costos/tarifas/**")
                    .hasAnyRole(ROLE_OPERADOR, ROLE_ADMIN)
                .pathMatchers(HttpMethod.PUT, "/api/costos/tarifas/**")
                    .hasAnyRole(ROLE_OPERADOR, ROLE_ADMIN)

                // --- TRANSPORTISTA ---
                // Puede ver los tramos asignados que tiene
                .pathMatchers(HttpMethod.GET, "/api/flota/tramos/asignados/**")
                    .hasAnyRole(ROLE_TRANSPORTISTA, ROLE_OPERADOR, ROLE_ADMIN)

                // Puede registrar un inicio o fin de tramo
                .pathMatchers(HttpMethod.POST, "/api/flota/tramos/inicio/**")
                    .hasAnyRole(ROLE_TRANSPORTISTA, ROLE_OPERADOR, ROLE_ADMIN)
                .pathMatchers(HttpMethod.POST, "/api/flota/tramos/fin/**")
                    .hasAnyRole(ROLE_TRANSPORTISTA, ROLE_OPERADOR, ROLE_ADMIN)

                // =====================
                // Cualquier otro endpoint:
                // - Requiere estar autenticado
                // - Pero la autorización fina la resuelve cada MS con @PreAuthorize
                // =====================
                .anyExchange().authenticated()
            )

            // OAuth2 Resource Server con JWT de Keycloak
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor()))
            )

            .build();
    }

    /**
     * Converter reactivo que transforma el Jwt de Keycloak en Authentication
     * con los GrantedAuthorities (ROLE_...) adecuados.
     *
     * Lo separamos en un método/bean para que quede testeable y reutilizable.
     */
    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        JwtAuthenticationConverter delegate = new JwtAuthenticationConverter();
        delegate.setJwtGrantedAuthoritiesConverter(new KeycloakAuthoritiesConverter(KEYCLOAK_CLIENT_IDS));
        return new ReactiveJwtAuthenticationConverterAdapter(delegate);
    }

    /**
     * Converter imperativo que:
     * - Extrae roles de realm_access.roles
     * - Extrae roles de resource_access[clientId].roles
     * - Les agrega el prefijo "ROLE_" para que Spring Security los entienda.
     *
     * Ej: "CLIENTE" -> "ROLE_CLIENTE"
     */
    private static class KeycloakAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

        private final Collection<String> clientIds;

        private KeycloakAuthoritiesConverter(Collection<String> clientIds) {
            this.clientIds = clientIds;
        }

        @Override
        public Collection<GrantedAuthority> convert(Jwt jwt) {
            Set<String> roles = new HashSet<>();

            // --- Roles a nivel realm ---
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null) {
                Object realmRoles = realmAccess.get("roles");
                if (realmRoles instanceof Collection<?>) {
                    ((Collection<?>) realmRoles).forEach(r -> roles.add(String.valueOf(r)));
                }
            }

            // --- Roles a nivel client (resource_access) ---
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            if (resourceAccess != null) {
                for (String clientId : clientIds) {
                    Object client = resourceAccess.get(clientId);
                    if (client instanceof Map<?, ?> clientMap) {
                        Object clientRoles = clientMap.get("roles");
                        if (clientRoles instanceof Collection<?>) {
                            ((Collection<?>) clientRoles).forEach(r -> roles.add(String.valueOf(r)));
                        }
                    }
                }
            }

            // Mapear "CLIENTE" -> "ROLE_CLIENTE"
            return roles.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(r -> !r.isEmpty())
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toSet());
        }
    }
}
