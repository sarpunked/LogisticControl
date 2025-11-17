package backend.noche._k8.ms_flota.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import backend.noche._k8.ms_flota.dto.TransportistaCreateDto;
import backend.noche._k8.ms_flota.dto.TransportistaDto;
import backend.noche._k8.ms_flota.dto.TransportistaUpdateDto;
import backend.noche._k8.ms_flota.services.TransportistaService;

@RestController
@RequestMapping("/transportistas")
@Validated
public class TransportistaController {

    private final TransportistaService transportistaService;

    public TransportistaController(TransportistaService transportistaService) {
        this.transportistaService = transportistaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<TransportistaDto> getAll() {
        return transportistaService.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public TransportistaDto getById(@PathVariable Long id) {
        return transportistaService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public TransportistaDto create(@Valid @RequestBody TransportistaCreateDto dto) {
        return transportistaService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public TransportistaDto update(@PathVariable Long id,
                                   @Valid @RequestBody TransportistaUpdateDto dto) {
        return transportistaService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void delete(@PathVariable Long id) {
        transportistaService.delete(id);
    }
}
