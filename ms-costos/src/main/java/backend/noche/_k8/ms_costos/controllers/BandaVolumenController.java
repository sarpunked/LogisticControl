package backend.noche._k8.ms_costos.controllers;

import backend.noche._k8.ms_costos.entidades.BandaVolumen;
import backend.noche._k8.ms_costos.repository.BandaVolumenRepository;
//import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controlador para la gestión de bandas de volumen.
 * Proporciona endpoints para realizar operaciones CRUD en las bandas de volumen.
 */
@RestController
@RequestMapping("/bandas-volumen")
public class BandaVolumenController {

    private final BandaVolumenRepository repo;

    public BandaVolumenController(BandaVolumenRepository repo) {
        this.repo = repo;
    }

    /**
     * Obtiene todas las bandas de volumen.
     * @return una lista de todas las bandas de volumen.
     */
    @GetMapping
    public List<BandaVolumen> findAll() {
        return repo.findAll();
    }

    /**
     * Obtiene una banda de volumen por su ID.
     * @param id el ID de la banda de volumen.
     * @return la banda de volumen encontrada.
     * @throws ResponseStatusException si no se encuentra la banda.
     */
    @GetMapping("/{id}")
    public BandaVolumen findById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Banda no encontrada"));
    }

    /**
     * Crea una nueva banda de volumen.
     * @param body la banda de volumen a crear.
     * @return la banda de volumen creada.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BandaVolumen create(/*@Valid*/ @RequestBody BandaVolumen body) {
        return repo.save(body);
    }

    /**
     * Actualiza una banda de volumen existente.
     * @param id el ID de la banda de volumen a actualizar.
     * @param body la banda de volumen con los datos actualizados.
     * @return la banda de volumen actualizada.
     * @throws ResponseStatusException si no se encuentra la banda.
     */
    @PutMapping("/{id}")
    public BandaVolumen update(@PathVariable Long id, /*@Valid*/ @RequestBody BandaVolumen body) {
        BandaVolumen actual = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Banda no encontrada"));
        actual.setVolMinM3(body.getVolMinM3());
        actual.setVolMaxM3(body.getVolMaxM3());
        actual.setCostoBaseKm(body.getCostoBaseKm());
        return repo.save(actual);
    }

    /**
     * Elimina una banda de volumen por su ID.
     * @param id el ID de la banda de volumen a eliminar.
     * @throws ResponseStatusException si no se encuentra la banda.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Banda no encontrada");
        }
        repo.deleteById(id);
    }
}
