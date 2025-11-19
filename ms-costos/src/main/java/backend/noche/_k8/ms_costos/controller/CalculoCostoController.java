package backend.noche._k8.ms_costos.controllers;

import backend.noche._k8.ms_costos.entidades.BandaVolumen;
import backend.noche._k8.ms_costos.entidades.CalculoCosto;
import backend.noche._k8.ms_costos.repository.BandaVolumenRepository;
import backend.noche._k8.ms_costos.repository.CalculoCostoRepository;
//import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controlador para la gestión de cálculos de costo.
 * Proporciona endpoints para realizar operaciones CRUD en los cálculos de costo.
 */
@RestController
@RequestMapping("/calculos-costo")
public class CalculoCostoController {

    private final CalculoCostoRepository repo;
    private final BandaVolumenRepository bandas;

    public CalculoCostoController(CalculoCostoRepository repo, BandaVolumenRepository bandas) {
        this.repo = repo;
        this.bandas = bandas;
    }

    /**
     * Obtiene todos los cálculos de costo.
     * @return una lista de todos los cálculos de costo.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public List<CalculoCosto> findAll() {
        return repo.findAll();
    }

    /**
     * Obtiene un cálculo de costo por su ID.
     * @param id el ID del cálculo de costo.
     * @return el cálculo de costo encontrado.
     * @throws ResponseStatusException si no se encuentra el cálculo.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public CalculoCosto findById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cálculo no encontrado"));
    }

    /**
     * Obtiene los cálculos de costo por ID de tramo.
     * @param idTramo el ID del tramo.
     * @return una lista de cálculos de costo para el tramo especificado.
     */
    @GetMapping("/por-tramo/{idTramo}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public List<CalculoCosto> findByTramo(@PathVariable Long idTramo) {
        return repo.findByIdTramo(idTramo);
    }

    /**
     * Obtiene los cálculos de costo por ID de camión.
     * @param idCamion el ID del camión.
     * @return una lista de cálculos de costo para el camión especificado.
     */
    @GetMapping("/por-camion/{idCamion}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public List<CalculoCosto> findByCamion(@PathVariable Long idCamion) {
        return repo.findByIdCamion(idCamion);
    }

    /**
     * Crea un nuevo cálculo de costo.
     * @param body el cálculo de costo a crear.
     * @return el cálculo de costo creado.
     * @throws ResponseStatusException si no se proporciona una banda de volumen o si la banda no existe.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CalculoCosto create(/*@Valid */@RequestBody CalculoCosto body) {
        if (body.getBanda() == null || body.getBanda().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se requiere banda de volumen");
        }
        BandaVolumen banda = bandas.findById(body.getBanda().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Banda inexistente"));
        body.setBanda(banda);
        return repo.save(body);
    }

    /**
     * Actualiza un cálculo de costo existente.
     * @param id el ID del cálculo de costo a actualizar.
     * @param body el cálculo de costo con los datos actualizados.
     * @return el cálculo de costo actualizado.
     * @throws ResponseStatusException si no se encuentra el cálculo o si la banda de volumen no existe.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CalculoCosto update(@PathVariable Long id, /* @Valid */ @RequestBody CalculoCosto body) {
        CalculoCosto actual = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cálculo no encontrado"));

        if (body.getBanda() != null && body.getBanda().getId() != null) {
            BandaVolumen banda = bandas.findById(body.getBanda().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Banda inexistente"));
            actual.setBanda(banda);
        }
        actual.setIdTramo(body.getIdTramo());
        actual.setIdCamion(body.getIdCamion());
        actual.setDistKm(body.getDistKm());
        actual.setCostoKm(body.getCostoKm());
        actual.setConsumoLitros(body.getConsumoLitros());
        actual.setCostoCombustible(body.getCostoCombustible());
        actual.setCostoEstadia(body.getCostoEstadia());
        actual.setCostoTotal(body.getCostoTotal());
        return repo.save(actual);
    }

    /**
     * Elimina un cálculo de costo por su ID.
     * @param id el ID del cálculo de costo a eliminar.
     * @throws ResponseStatusException si no se encuentra el cálculo.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cálculo no encontrado");
        }
        repo.deleteById(id);
    }
}
