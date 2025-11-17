package backend.noche._k8.ms_flota.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadCloseDto;
import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadCreateDto;
import backend.noche._k8.ms_flota.dto.BloqueoDisponibilidadDto;
import backend.noche._k8.ms_flota.dto.CamionDto;
import backend.noche._k8.ms_flota.services.BloqueoDisponibilidadService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bloqueos")
@Validated
public class BloqueoDisponibilidadController {

    private final BloqueoDisponibilidadService bloqueoService;

    public BloqueoDisponibilidadController(BloqueoDisponibilidadService bloqueoService) {
        this.bloqueoService = bloqueoService;
    }

    @GetMapping("/camiones-disponibles")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<CamionDto> obtenerCamionesDisponibles() {
        return bloqueoService.obtenerCamionesDisponibles();
    }

    @GetMapping("/activos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<BloqueoDisponibilidadDto> obtenerBloqueosActivos() {
        return bloqueoService.obtenerBloqueosActivos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public BloqueoDisponibilidadDto asignarCamion(@Valid @RequestBody BloqueoDisponibilidadCreateDto dto) {
        return bloqueoService.asignarCamionATramo(dto);
    }

    @PatchMapping("/{idBloqueo}/finalizar")
    @PreAuthorize("hasAnyRole('TRANSPORTISTA', 'ADMINISTRADOR')")
    public BloqueoDisponibilidadDto finalizar(@PathVariable Long idBloqueo,
                                              @Valid @RequestBody BloqueoDisponibilidadCloseDto dto) {
        return bloqueoService.finalizarBloqueo(idBloqueo, dto);
    }
}
