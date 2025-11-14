package backend.noche._k8.ms_logistica.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CrearSolicitudRequest {

    @NotNull
    private ClienteDTO cliente;

    @NotNull
    private ContenedorDTO contenedor;

    @NotNull
    private UbicacionDTO origen;

    @NotNull
    private UbicacionDTO destino;


    @Data
    public static class ClienteDTO {
        @NotNull
        private String nombre;
        @NotNull
        private String apellido;
        @NotNull
        private String email;
        private String telefono;
    }

    @Data
    public static class ContenedorDTO {
        @NotNull
        private BigDecimal pesoKg;
        @NotNull
        private BigDecimal volumenM3;
    }

    @Data
    public static class UbicacionDTO {
        @NotNull
        private String direccion;
        private BigDecimal lat;
        private BigDecimal lng;
    }
}
