package backend.noche._k8.ms_flota.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadCreateDto;
import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadDto;
import backend.noche._k8.ms_flota.entities.BloqueoDisponibilidad;
import backend.noche._k8.ms_flota.entities.Camion;

@Component
public class BloqueoDisponibilidadMapper {

    public BloqueoDisponibilidadDto toDto(BloqueoDisponibilidad entity) {
        if (entity == null) {
            return null;
        }
        return BloqueoDisponibilidadDto.builder()
                .id(entity.getId())
                .camionId(entity.getCamion() != null ? entity.getCamion().getId() : null)
                .dominioCamion(entity.getCamion() != null ? entity.getCamion().getDominio() : null)
                .idTramo(entity.getIdTramo())
                .desde(entity.getDesde())
                .hasta(entity.getHasta())
                .motivo(entity.getMotivo())
                .build();
    }

    public BloqueoDisponibilidad toEntity(BloqueoDisponibilidadCreateDto dto, Camion camion, LocalDateTime desde) {
        if (dto == null || camion == null) {
            return null;
        }
        return BloqueoDisponibilidad.builder()
                .camion(camion)
                .idTramo(dto.getIdTramo())
                .desde(desde)
                .hasta(dto.getHasta())
                .motivo(dto.getMotivo())
                .build();
    }
}
