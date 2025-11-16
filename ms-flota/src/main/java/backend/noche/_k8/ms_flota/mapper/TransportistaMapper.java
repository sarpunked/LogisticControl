package backend.noche._k8.ms_flota.mapper;

import org.springframework.stereotype.Component;

import backend.noche._k8.ms_flota.dto.TransportistaCreateDto;
import backend.noche._k8.ms_flota.dto.TransportistaDto;
import backend.noche._k8.ms_flota.dto.TransportistaUpdateDto;
import backend.noche._k8.ms_flota.entities.Transportista;

@Component
public class TransportistaMapper {

    public TransportistaDto toDto(Transportista entity) {
        if (entity == null) {
            return null;
        }

        return TransportistaDto.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .telefono(entity.getTelefono())
                .build();
    }

    public Transportista toEntity(TransportistaCreateDto dto) {
        if (dto == null) {
            return null;
        }

        return Transportista.builder()
                .nombre(dto.getNombre())
                .telefono(dto.getTelefono())
                .build();
    }

    public void updateEntity(TransportistaUpdateDto dto, Transportista entity) {
        if (dto == null || entity == null) {
            return;
        }

        if (dto.getNombre() != null) {
            entity.setNombre(dto.getNombre());
        }
        if (dto.getTelefono() != null) {
            entity.setTelefono(dto.getTelefono());
        }
    }
}
