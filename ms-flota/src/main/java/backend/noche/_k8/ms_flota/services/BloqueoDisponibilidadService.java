package backend.noche._k8.ms_flota.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadCloseDto;
import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadCreateDto;
import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadDto;
import backend.noche._k8.ms_flota.dto.CamionDto;
import backend.noche._k8.ms_flota.entities.BloqueoDisponibilidad;
import backend.noche._k8.ms_flota.entities.Camion;
import backend.noche._k8.ms_flota.mapper.BloqueoDisponibilidadMapper;
import backend.noche._k8.ms_flota.mapper.CamionMapper;
import backend.noche._k8.ms_flota.repository.BloqueoDisponibilidadRepository;
import backend.noche._k8.ms_flota.repository.CamionRepository;

@Service
public class BloqueoDisponibilidadService {

    private final BloqueoDisponibilidadRepository bloqueoRepository;
    private final CamionRepository camionRepository;
    private final CamionMapper camionMapper;
    private final BloqueoDisponibilidadMapper bloqueoMapper;

    public BloqueoDisponibilidadService(BloqueoDisponibilidadRepository bloqueoRepository,
                                        CamionRepository camionRepository,
                                        CamionMapper camionMapper,
                                        BloqueoDisponibilidadMapper bloqueoMapper) {
        this.bloqueoRepository = bloqueoRepository;
        this.camionRepository = camionRepository;
        this.camionMapper = camionMapper;
        this.bloqueoMapper = bloqueoMapper;
    }

    public List<CamionDto> obtenerCamionesDisponibles() {
        return camionRepository.findByDisponible(true)
                .stream()
                .filter(camion -> !bloqueoRepository.existsByCamion_IdAndHastaIsNull(camion.getId()))
                .map(camionMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<BloqueoDisponibilidadDto> obtenerBloqueosActivos() {
        return bloqueoRepository.findByHastaIsNull()
                .stream()
                .map(bloqueoMapper::toDto)
                .collect(Collectors.toList());
    }

    public BloqueoDisponibilidadDto asignarCamionATramo(BloqueoDisponibilidadCreateDto dto) {
        Camion camion = camionRepository.findById(dto.getCamionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Camion no encontrado"));

        if (Boolean.FALSE.equals(camion.getDisponible())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El camión no está marcado como disponible");
        }

        if (bloqueoRepository.existsByCamion_IdAndHastaIsNull(camion.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El camión ya está asignado a un tramo");
        }

        LocalDateTime desde = dto.getDesde() != null ? dto.getDesde() : LocalDateTime.now();
        if (dto.getHasta() != null && !dto.getHasta().isAfter(desde)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha 'hasta' debe ser posterior a 'desde'");
        }

        BloqueoDisponibilidad bloqueo = bloqueoMapper.toEntity(dto, camion, desde);
        BloqueoDisponibilidad guardado = bloqueoRepository.save(bloqueo);

        camion.setDisponible(false);
        camionRepository.save(camion);

        return bloqueoMapper.toDto(guardado);
    }

    public BloqueoDisponibilidadDto finalizarBloqueo(Long idBloqueo, BloqueoDisponibilidadCloseDto dto) {
        BloqueoDisponibilidad bloqueo = bloqueoRepository.findById(idBloqueo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueo no encontrado"));

        if (bloqueo.getHasta() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El bloqueo ya fue finalizado");
        }

        LocalDateTime hasta = dto.getHasta() != null ? dto.getHasta() : LocalDateTime.now();
        if (!hasta.isAfter(bloqueo.getDesde())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha de cierre debe ser posterior al inicio");
        }

        bloqueo.setHasta(hasta);
        BloqueoDisponibilidad actualizado = bloqueoRepository.save(bloqueo);

        Camion camion = bloqueo.getCamion();
        camion.setDisponible(true);
        camionRepository.save(camion);

        return bloqueoMapper.toDto(actualizado);
    }
}
