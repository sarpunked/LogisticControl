package backend.noche._k8.gateway.config;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
 * Configuración central de seguridad del Gateway (WebFlux/Reactivo).
 * - Valida JWT emitidos por Keycloak.
 * - Define qué endpoints puede llamar cada rol de negocio.
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    // === Roles de negocio (tal cual en Keycloak) ===
    private static final String ROLE_CLIENTE        = "CLIENTE";
    private static final String ROLE_ADMINISTRADOR  = "ADMINISTRADOR";
    private static final String ROLE_TRANSPORTISTA  = "TRANSPORTISTA";

    // ClientIDs de Keycloak donde pueden venir los roles (resource_access)
    private static final List<String> KEYCLOAK_CLIENT_IDS = List.of(
            "tpi-api-gateway",
            "api-gateway",
            "servicio-logistica",
            "servicio-flota",
            "servicio-costos"
    );

    /**
     * Cadena de filtros de seguridad para Spring WebFlux (reactivo).
     */@Bean
public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

    return http
        .csrf(ServerHttpSecurity.CsrfSpec::disable)
        .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
        .formLogin(ServerHttpSecurity.FormLoginSpec::disable)

        .authorizeExchange(auth -> auth
            // SWAGGER COMPLETO
            .pathMatchers(
                "/swagger-ui.html",
                "/swagger-ui/",
                "/swagger-ui/index.html",
                "/swagger-ui/**",
                "/v3/api-docs",
                "/v3/api-docs/**",
                "/v3/api-docs/swagger-config",
                "/webjars/**"
            ).permitAll()

            // ACTUATOR
            .pathMatchers("/actuator/**", "/actuator/health/**").permitAll()

            // CORS PREFLIGHT
            .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            // RESTO = JWT
            .anyExchange().authenticated()
        )

        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> 
            jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor())
        ))

        .build();
}


    /**
     * Converter reactivo que transforma el Jwt de Keycloak en Authentication
     * con los GrantedAuthorities (ROLE_...) adecuados.
     */
    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakAuthoritiesConverter(KEYCLOAK_CLIENT_IDS));
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    /**
     * Converter que extrae roles de Keycloak:
     * - realm_access.roles
     * - resource_access[clientId].roles
     * Y les agrega el prefijo "ROLE_" para Spring Security.
     */
    private static class KeycloakAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

        private final Collection<String> clientIds;

        private KeycloakAuthoritiesConverter(Collection<String> clientIds) {
            this.clientIds = clientIds;
        }

        @Override
        public Collection<GrantedAuthority> convert(Jwt jwt) {
            Set<String> roles = new HashSet<>();

            // Roles a nivel realm
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null) {
                Object realmRoles = realmAccess.get("roles");
                if (realmRoles instanceof Collection<?>) {
                    ((Collection<?>) realmRoles).forEach(r -> roles.add(String.valueOf(r)));
                }
            }

            // Roles a nivel client (resource_access)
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
                .filter(r -> r != null && !r.trim().isEmpty())
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toSet());
        }
    }
}
