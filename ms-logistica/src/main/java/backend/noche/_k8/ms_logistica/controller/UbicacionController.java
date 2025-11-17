package backend.noche._k8.ms_logistica.controller;

import backend.noche._k8.ms_logistica.entidades.Ubicacion;
import backend.noche._k8.ms_logistica.repository.UbicacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/logistica/ubicaciones")
@RequiredArgsConstructor
public class UbicacionController {

    private final UbicacionRepository ubicacionRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<List<Map<String, Object>>> listarUbicaciones() {
        List<Ubicacion> ubicaciones = ubicacionRepository.findAll();
        List<Map<String, Object>> resultado = ubicaciones.stream()
            .map(u -> (Map<String, Object>) (Map<?, ?>) Map.of(
                "idUbicacion", u.getId(),
                "direccion", u.getDireccion(),
                "latitud", u.getLat(),
                "longitud", u.getLng()
            ))
            .toList();
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<Map<String, Object>> obtenerUbicacion(@PathVariable Long id) {
        Ubicacion ubicacion = ubicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
        Map<String, Object> resultado = Map.of(
            "idUbicacion", ubicacion.getId(),
            "direccion", ubicacion.getDireccion(),
            "latitud", ubicacion.getLat(),
            "longitud", ubicacion.getLng()
        );
        return ResponseEntity.ok(resultado);
    }
}
