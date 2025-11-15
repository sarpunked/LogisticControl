package backend.noche._k8.ms_flota.mapper;

import org.springframework.stereotype.Component;

import backend.noche._k8.ms_flota.dto.CamionCreateDto;
import backend.noche._k8.ms_flota.dto.CamionDto;
import backend.noche._k8.ms_flota.dto.CamionUpdateDto;
import backend.noche._k8.ms_flota.entities.Camion;
import backend.noche._k8.ms_flota.entities.Transportista;
import backend.noche._k8.ms_flota.repository.TransportistaRepository;

@Component
public class CamionMapper {

    private final TransportistaRepository transportistaRepository;

    public CamionMapper(TransportistaRepository transportistaRepository) {
        this.transportistaRepository = transportistaRepository;
    }

    public CamionDto toDto(Camion camion) {
        if (camion == null) {
            return null;
        }

        return CamionDto.builder()
                .id(camion.getId())
                .dominio(camion.getDominio())
                .capacidadPesoKg(camion.getCapacidadPesoKg())
                .capacidadVolumenM3(camion.getCapacidadVolumenM3())
                .costoBaseKm(camion.getCostoBaseKm())
                .consumoPromLitrosKm(camion.getConsumoPromLitrosKm())
                .disponible(camion.getDisponible())
                .transportistaId(camion.getTransportista() != null ? camion.getTransportista().getId() : null)
                .build();
    }

    public Camion toEntity(CamionCreateDto dto) {
        if (dto == null) {
            return null;
        }

        Camion camion = Camion.builder()
                .dominio(dto.getDominio())
                .capacidadPesoKg(dto.getCapacidadPesoKg())
                .capacidadVolumenM3(dto.getCapacidadVolumenM3())
                .costoBaseKm(dto.getCostoBaseKm())
                .consumoPromLitrosKm(dto.getConsumoPromLitrosKm())
                .disponible(dto.getDisponible() != null ? dto.getDisponible() : true)
                .build();

        if (dto.getTransportistaId() != null) {
            Transportista transportista = transportistaRepository.findById(dto.getTransportistaId())
                    .orElseThrow(() -> new RuntimeException("Transportista no encontrado"));
            camion.setTransportista(transportista);
        }

        return camion;
    }

    public void updateEntity(CamionUpdateDto dto, Camion camion) {
        if (dto == null || camion == null) {
            return;
        }

        if (dto.getDominio() != null) {
            camion.setDominio(dto.getDominio());
        }
        if (dto.getCapacidadPesoKg() != null) {
            camion.setCapacidadPesoKg(dto.getCapacidadPesoKg());
        }
        if (dto.getCapacidadVolumenM3() != null) {
            camion.setCapacidadVolumenM3(dto.getCapacidadVolumenM3());
        }
        if (dto.getCostoBaseKm() != null) {
            camion.setCostoBaseKm(dto.getCostoBaseKm());
        }
        if (dto.getConsumoPromLitrosKm() != null) {
            camion.setConsumoPromLitrosKm(dto.getConsumoPromLitrosKm());
        }
        if (dto.getDisponible() != null) {
            camion.setDisponible(dto.getDisponible());
        }
        if (dto.getTransportistaId() != null) {
            Transportista transportista = transportistaRepository.findById(dto.getTransportistaId())
                    .orElseThrow(() -> new RuntimeException("Transportista no encontrado"));
            camion.setTransportista(transportista);
        }
    }
}
