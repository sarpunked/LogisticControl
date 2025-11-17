package backend.noche._k8.ms_logistica.client;

import org.springframework.beans.factory.annotation.Value;
import backend.noche._k8.ms_logistica.dto.GoogleMapsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Component
@RequiredArgsConstructor
public class GoogleMapsClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${google.maps.api-key:}")
    private String apiKey;

    public GoogleMapsResponseDTO obtenerDistancia(String origen, String destino) {

        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("⚠️ ADVERTENCIA: Google Maps API Key no configurada. Usando valores por defecto.");
            return fallback();
        }

        try {
            System.out.println("🔄 Llamando a Google Maps API...");
            System.out.println("  Origen: " + origen);
            System.out.println("  Destino: " + destino);
            
            var response = webClientBuilder.build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("maps.googleapis.com")
                            .path("/maps/api/distancematrix/json")
                            .queryParam("origins", origen)
                            .queryParam("destinations", destino)
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                        Mono.error(new RuntimeException("Error HTTP " + clientResponse.statusCode() + " llamando a Google Maps")))
                    .bodyToMono(MapaResponse.class)
                    .block();

            if (response == null ||
                    response.rows == null ||
                    response.rows.length == 0 ||
                    response.rows[0].elements.length == 0) {
                System.out.println("⚠️ Respuesta vacía de Google Maps");
                return fallback();
            }

            double metros = response.rows[0].elements[0].distance.value;
            double segundos = response.rows[0].elements[0].duration.value;

            GoogleMapsResponseDTO dto = new GoogleMapsResponseDTO();
            dto.setDistanciaKm(metros / 1000.0);
            dto.setTiempoSegundos(segundos);

            System.out.println("✅ Google Maps respondió correctamente:");
            System.out.println("  Distancia: " + dto.getDistanciaKm() + " km");
            System.out.println("  Tiempo: " + (segundos / 3600.0) + " horas");

            return dto;

        } catch (Exception e) {
            System.out.println("❌ Error llamando a Google Maps: " + e.getMessage());
            e.printStackTrace();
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class MapaResponse {
        @JsonProperty("rows")
        public Row[] rows;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Row {
        @JsonProperty("elements")
        public Element[] elements;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Element {
        @JsonProperty("distance")
        public NumericValue distance;
        @JsonProperty("duration")
        public NumericValue duration;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class NumericValue {
        @JsonProperty("value")
        public long value;
        @JsonProperty("text")
        public String text;
    }
}
