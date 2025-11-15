package backend.noche._k8.ms_flota.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import backend.noche._k8.ms_flota.dto.CamionCreateDto;
import backend.noche._k8.ms_flota.dto.CamionDto;
import backend.noche._k8.ms_flota.dto.CamionUpdateDto;
import backend.noche._k8.ms_flota.entities.Camion;
import backend.noche._k8.ms_flota.mapper.CamionMapper;
import backend.noche._k8.ms_flota.repository.CamionRepository;

@Service
public class CamionService {

    private final CamionRepository camionRepository;
    private final CamionMapper camionMapper;

    public CamionService(CamionRepository camionRepository, CamionMapper camionMapper) {
        this.camionRepository = camionRepository;
        this.camionMapper = camionMapper;
    }
    
    public List<CamionDto> getAllTrucks(CamionCreateDto camionCreateDto) {
        List<CamionDto> camiones = camionRepository.findAll()
            .stream()
            .map(camionMapper::toDto)
            .collect(Collectors.toList());
        return camiones;
    }

    public Optional<CamionDto> getOneTruck(Long id) {
        Optional<CamionDto> camion = camionRepository.findById(id)
                .map(camionMapper::toDto);
        if (camion.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Camion no encontrado");
        }
        return camion;
    }

    public CamionDto createTruck(CamionCreateDto camionCreateDto) {
        Camion camion = camionMapper.toEntity(camionCreateDto);
        Camion savedCamion = camionRepository.save(camion);
        return camionMapper.toDto(savedCamion);
    }

    public CamionDto updateTruck(Long id, CamionUpdateDto camionCreateDto) {
        Camion camion = camionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Camión no encontrado"));
        camionMapper.updateEntity(camionCreateDto, camion);
        Camion updatedCamion = camionRepository.save(camion);
        return camionMapper.toDto(updatedCamion);
    }
}
