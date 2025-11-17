package backend.noche._k8.gateway.filter;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Filtro global para logging de todas las requests que pasan por el Gateway.
 *
 * Responsabilidades:
 * - Generar y propagar un ID de correlación (X-Request-Id).
 * - Loguear request (método, path, cliente).
 * - Loguear usuario autenticado y roles (si existe).
 * - Medir tiempo de respuesta y loguear status.
 *
 * Este filtro se ejecuta con alta prioridad para que el resto de la cadena
 * ya tenga el correlationId disponible.
 */
@Slf4j
@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final String HEADER_REQUEST_ID = "X-Request-Id";
    private static final String MDC_REQUEST_ID = "requestId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        final long startTime = System.currentTimeMillis();

        ServerHttpRequest originalRequest = exchange.getRequest();

        // Generar un ID de correlación único
        String tempRequestId = originalRequest.getHeaders().getFirst(HEADER_REQUEST_ID);
        if (tempRequestId == null || tempRequestId.isBlank()) {
            tempRequestId = UUID.randomUUID().toString();
        }
        final String requestId = tempRequestId;

        // Mutar el request para incluir el header de correlación
        ServerHttpRequest mutatedRequest = originalRequest.mutate()
            .header(HEADER_REQUEST_ID, requestId)
            .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
            .request(mutatedRequest)
            .build();

        // Guardar en MDC para que aparezca en todos los logs de esta request
        MDC.put(MDC_REQUEST_ID, requestId);

        String method = originalRequest.getMethod() != null
                ? originalRequest.getMethod().name()
                : "UNKNOWN";

        String fullPath = originalRequest.getURI().getPath();
        String query = originalRequest.getURI().getQuery();
        if (query != null && !query.isBlank()) {
            fullPath = fullPath + "?" + query;
        }

        InetSocketAddress remoteAddress = originalRequest.getRemoteAddress();
        String clientIp = remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown";

        log.info("[{}] Incoming request: {} {} from {}", requestId, method, fullPath, clientIp);

        // Ejecutar el chain.filter una única vez y adjuntar hooks comunes
        var filtered = chain.filter(mutatedExchange)
            .doOnSuccess(ignored -> {
                long duration = System.currentTimeMillis() - startTime;
                var status = mutatedExchange.getResponse().getStatusCode();
                log.info("[{}] Request completed in {} ms with status: {}",
                        requestId, duration, status);
            })
            .doOnError(throwable -> {
                long duration = System.currentTimeMillis() - startTime;
                var status = mutatedExchange.getResponse().getStatusCode();
                log.error("[{}] Request failed in {} ms with status: {} - error: {}",
                        requestId, duration, status, throwable.toString());
            })
            .doFinally(signalType -> {
                // Limpiamos el MDC para no contaminar otros threads/requests
                MDC.remove(MDC_REQUEST_ID);
            });

        // Obtenemos el Authentication (si existe) desde el contexto reactivo.
        // Evitamos defaultIfEmpty(null) (provocaba NPE). En su lugar usamos
        // flatMap + switchIfEmpty para cubrir ambos casos.
        return ReactiveSecurityContextHolder.getContext()
            .flatMap(ctx -> {
                var auth = ctx.getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    String username = auth.getName();
                    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
                    String roles = authorities == null
                            ? ""
                            : authorities.stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.joining(", "));

                    log.info("[{}] Authenticated user: {} roles: [{}]",
                            requestId, username, roles);
                } else {
                    log.info("[{}] Unauthenticated request", requestId);
                }
                return filtered;
            })
            .switchIfEmpty(Mono.defer(() -> {
                // No hay contexto de seguridad: tratamos como request no autenticada
                log.info("[{}] Unauthenticated request", requestId);
                return filtered;
            }));
    }

    @Override
    public int getOrder() {
        // Alta prioridad para ejecutarse antes que otros filtros
        return -1;
    }
}
