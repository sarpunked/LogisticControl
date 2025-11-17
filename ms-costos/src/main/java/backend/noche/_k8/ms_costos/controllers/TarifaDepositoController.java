package backend.noche._k8.ms_costos.controllers;

import backend.noche._k8.ms_costos.entidades.TarifaDeposito;
import backend.noche._k8.ms_costos.repository.TarifaDepositoRepository;
//import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Controlador para la gestión de tarifas de depósito.
 * Proporciona endpoints para realizar operaciones CRUD en las tarifas de depósito.
 */
@RestController
@RequestMapping("/tarifas-deposito")
public class TarifaDepositoController {

    private final TarifaDepositoRepository repo;

    public TarifaDepositoController(TarifaDepositoRepository repo) {
        this.repo = repo;
    }

    /**
     * Obtiene todas las tarifas de depósito.
     * @return una lista de todas las tarifas de depósito.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public List<TarifaDeposito> findAll() {
        return repo.findAll();
    }

    /**
     * Obtiene una tarifa de depósito por su ID.
     * @param id el ID de la tarifa de depósito.
     * @return la tarifa de depósito encontrada.
     * @throws ResponseStatusException si no se encuentra la tarifa.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public TarifaDeposito findById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada"));
    }

    /**
     * Obtiene las tarifas de depósito por ID de depósito.
     * @param idDeposito el ID del depósito.
     * @return una lista de tarifas de depósito para el depósito especificado.
     */
    @GetMapping("/por-deposito/{idDeposito}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public List<TarifaDeposito> findByDeposito(@PathVariable Long idDeposito) {
        return repo.findByIdDeposito(idDeposito);
    }

    /**
     * Obtiene la tarifa de depósito vigente para una fecha dada.
     * @param idDeposito el ID del depósito.
     * @param fecha la fecha para la cual se busca la tarifa vigente.
     * @return la tarifa de depósito vigente para la fecha especificada.
     * @throws ResponseStatusException si no se encuentra una tarifa vigente para la fecha.
     */
    @GetMapping("/por-deposito/{idDeposito}/vigente")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public TarifaDeposito vigenteParaFecha(@PathVariable Long idDeposito,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return repo.findByIdDeposito(idDeposito).stream()
                .filter(t -> !t.getVigenciaDesde().isAfter(fecha) &&
                        (t.getVigenciaHasta() == null || !t.getVigenciaHasta().isBefore(fecha)))
                .max(Comparator.comparing(TarifaDeposito::getVigenciaDesde))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay tarifa vigente para la fecha"));
    }

    /**
     * Crea una nueva tarifa de depósito.
     * @param body la tarifa de depósito a crear.
     * @return la tarifa de depósito creada.
     * @throws ResponseStatusException si el rango de vigencia es inválido.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public TarifaDeposito create(/*@Valid*/ @RequestBody TarifaDeposito body) {
        if (body.getVigenciaHasta() != null && body.getVigenciaHasta().isBefore(body.getVigenciaDesde())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rango de vigencia inválido");
        }
        return repo.save(body);
    }

    /**
     * Actualiza una tarifa de depósito existente.
     * @param id el ID de la tarifa de depósito a actualizar.
     * @param body la tarifa de depósito con los datos actualizados.
     * @return la tarifa de depósito actualizada.
     * @throws ResponseStatusException si no se encuentra la tarifa.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public TarifaDeposito update(@PathVariable Long id, /*@Valid*/ @RequestBody TarifaDeposito body) {
        TarifaDeposito actual = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada"));
        actual.setIdDeposito(body.getIdDeposito());
        actual.setCostoDiario(body.getCostoDiario());
        actual.setVigenciaDesde(body.getVigenciaDesde());
        actual.setVigenciaHasta(body.getVigenciaHasta());
        return repo.save(actual);
    }

    /**
     * Elimina una tarifa de depósito por su ID.
     * @param id el ID de la tarifa de depósito a eliminar.
     * @throws ResponseStatusException si no se encuentra la tarifa.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa no encontrada");
        }
        repo.deleteById(id);
    }
}
