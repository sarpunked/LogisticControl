package backend.noche._k8.ms_flota.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import backend.noche._k8.ms_flota.dto.CamionCreateDto;
import backend.noche._k8.ms_flota.dto.CamionDto;
import backend.noche._k8.ms_flota.dto.CamionUpdateDto;
import backend.noche._k8.ms_flota.services.CamionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/camiones")
@Validated
public class CamionController {

    private final CamionService camionService;

    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<CamionDto> getAll() {
        return camionService.getAllTrucks();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CamionDto getById(@PathVariable Long id) {
        return camionService.getOneTruck(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CamionDto create(@Valid @RequestBody CamionCreateDto dto) {
        return camionService.createTruck(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CamionDto update(@PathVariable Long id,
                            @Valid @RequestBody CamionUpdateDto dto) {
        return camionService.updateTruck(id, dto);
    }
}
