package backend.noche._k8.ms_logistica.client;

import org.springframework.beans.factory.annotation.Value;
import backend.noche._k8.ms_logistica.dto.GoogleMapsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class GoogleMapsClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${google.maps.api-key:}")
    private String apiKey;

    private static final String BASE_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";

    public GoogleMapsResponseDTO obtenerDistancia(String origen, String destino) {

        if (apiKey == null || apiKey.isBlank()) {
            return fallback();
        }

        try {
            var response = webClientBuilder.build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(BASE_URL)
                            .queryParam("origins", origen)
                            .queryParam("destinations", destino)
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                        Mono.error(new RuntimeException("Error llamando a Google Maps")))
                    .bodyToMono(MapaResponse.class)
                    .block();

            if (response == null ||
                    response.rows == null ||
                    response.rows.length == 0 ||
                    response.rows[0].elements.length == 0) {
                return fallback();
            }

            double metros = response.rows[0].elements[0].distance.value;
            double segundos = response.rows[0].elements[0].duration.value;

            GoogleMapsResponseDTO dto = new GoogleMapsResponseDTO();
            dto.setDistanciaKm(metros / 1000.0);
            dto.setTiempoSegundos(segundos);

            return dto;

        } catch (Exception e) {
            return fallback();
        }
    }

    private GoogleMapsResponseDTO fallback() {
        GoogleMapsResponseDTO dto = new GoogleMapsResponseDTO();
        dto.setDistanciaKm(0);
        dto.setTiempoSegundos(0);
        return dto;
    }

    // ----------- Clases internas para mapear JSON -----------

    private static class MapaResponse {
        public Row[] rows;
    }

    private static class Row {
        public Element[] elements;
    }

    private static class Element {
        public NumericValue distance;
        public NumericValue duration;
    }

    private static class NumericValue {
        public long value;
        public String text;
    }
}
