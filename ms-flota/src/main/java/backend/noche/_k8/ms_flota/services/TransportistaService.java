package backend.noche._k8.ms_flota.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import backend.noche._k8.ms_flota.dto.TransportistaCreateDto;
import backend.noche._k8.ms_flota.dto.TransportistaDto;
import backend.noche._k8.ms_flota.dto.TransportistaUpdateDto;
import backend.noche._k8.ms_flota.entities.Transportista;
import backend.noche._k8.ms_flota.mapper.TransportistaMapper;
import backend.noche._k8.ms_flota.repository.TransportistaRepository;

@Service
public class TransportistaService {

    private final TransportistaRepository transportistaRepository;
    private final TransportistaMapper transportistaMapper;

    public TransportistaService(TransportistaRepository transportistaRepository,
                                TransportistaMapper transportistaMapper) {
        this.transportistaRepository = transportistaRepository;
        this.transportistaMapper = transportistaMapper;
    }

    public List<TransportistaDto> getAll() {
        return transportistaRepository.findAll()
                .stream()
                .map(transportistaMapper::toDto)
                .collect(Collectors.toList());
    }

    public TransportistaDto getById(Long id) {
        Transportista transportista = transportistaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transportista no encontrado"));
        return transportistaMapper.toDto(transportista);
    }

    public TransportistaDto create(TransportistaCreateDto dto) {
        Transportista entity = transportistaMapper.toEntity(dto);
        Transportista saved = transportistaRepository.save(entity);
        return transportistaMapper.toDto(saved);
    }

    public TransportistaDto update(Long id, TransportistaUpdateDto dto) {
        Transportista transportista = transportistaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transportista no encontrado"));
        transportistaMapper.updateEntity(dto, transportista);
        Transportista updated = transportistaRepository.save(transportista);
        return transportistaMapper.toDto(updated);
    }

    public void delete(Long id) {
        if (!transportistaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transportista no encontrado");
        }
        transportistaRepository.deleteById(id);
    }
}
