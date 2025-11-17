package backend.noche._k8.ms_logistica.controller;

import backend.noche._k8.ms_logistica.dto.*;
import backend.noche._k8.ms_logistica.entidades.Ruta;
import backend.noche._k8.ms_logistica.entidades.Tramo;
import backend.noche._k8.ms_logistica.repository.RutaRepository;
import backend.noche._k8.ms_logistica.repository.SolicitudRepository;
import backend.noche._k8.ms_logistica.repository.TramoRepository;
import backend.noche._k8.ms_logistica.service.LogisticaService;

import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/logistica/solicitudes")

public class SolicitudController {

    private final LogisticaService logisticaService;
    private final SolicitudRepository solicitudRepo;
    private final RutaRepository rutaRepo;
    private final TramoRepository tramoRepo;

    public SolicitudController(LogisticaService logisticaService, 
                              SolicitudRepository solicitudRepo,
                              RutaRepository rutaRepo, 
                              TramoRepository tramoRepo) {
        this.logisticaService = logisticaService;
        this.solicitudRepo = solicitudRepo;
        this.rutaRepo = rutaRepo;
        this.tramoRepo = tramoRepo;
    }


    // ============================================
    // POST - Crear Solicitud
    // ============================================
    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<CrearSolicitudResponse> crearSolicitud(
            @Valid @RequestBody CrearSolicitudRequest request) {

        CrearSolicitudResponse response = logisticaService.crearSolicitud(request);
        return ResponseEntity.ok(response);
    }


    // ============================================
    // GET - Solicitud por ID
    // ============================================
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<SolicitudDTO> obtenerSolicitud(@PathVariable Long id) {

        var solicitud = solicitudRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

        SolicitudDTO dto = new SolicitudDTO();
        dto.setIdSolicitud(solicitud.getId());
        dto.setEstado(solicitud.getEstado().getCodigo());
        dto.setCostoEstimado(solicitud.getCostoEstimado());
        dto.setTiempoEstimadoHs(solicitud.getTiempoEstimadoHs());

        return ResponseEntity.ok(dto);
    }


    // ============================================
    // GET - Listar todas las solicitudes
    // ============================================
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<List<SolicitudDTO>> listarSolicitudes() {

        var lista = solicitudRepo.findAll();

        List<SolicitudDTO> dtos = lista.stream().map(s -> {
            SolicitudDTO dto = new SolicitudDTO();
            dto.setIdSolicitud(s.getId());
            dto.setEstado(s.getEstado().getCodigo());
            dto.setCostoEstimado(s.getCostoEstimado());
            dto.setTiempoEstimadoHs(s.getTiempoEstimadoHs());
            return dto;
        }).toList();

        return ResponseEntity.ok(dtos);
    }


    // ============================================
    // GET - Obtener Ruta de una solicitud
    // ============================================
    @GetMapping("/{id}/ruta")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<Map<String, Object>> obtenerRuta(@PathVariable Long id) {

        Ruta ruta = rutaRepo.findBySolicitudId(id)
                .orElseThrow(() -> new RuntimeException("Ruta no encontrada"));

        Map<String, Object> body = new HashMap<>();
        body.put("idRuta", ruta.getId());
        body.put("cantTramos", ruta.getCantTramos());
        body.put("cantDepositos", ruta.getCantDepositos());

        return ResponseEntity.ok(body);
    }


    // ============================================
    // GET → Tramos de una ruta
    // ============================================
    @GetMapping("/rutas/{idRuta}/tramos")
    @PreAuthorize("hasAnyRole('CLIENTE', 'TRANSPORTISTA', 'ADMINISTRADOR')")
    public ResponseEntity<List<TramoDTO>> obtenerTramos(@PathVariable Long idRuta) {

        List<Tramo> tramos = tramoRepo.findByRutaIdOrderByOrdenAsc(idRuta);

        List<TramoDTO> dtos = tramos.stream().map(t -> {
            TramoDTO dto = new TramoDTO();
            dto.setIdTramo(t.getId());
            dto.setOrden(t.getOrden());
            dto.setDistKm(t.getDistKm());
            dto.setTiempoHs(t.getTiempoAproxHs());
            return dto;
        }).toList();

        return ResponseEntity.ok(dtos);
    }
}
