package backend.noche._k8.ms_logistica.controller;

import backend.noche._k8.ms_logistica.entidades.Cliente;
import backend.noche._k8.ms_logistica.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/logistica/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteRepository clienteRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<List<Map<String, Object>>> listarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        List<Map<String, Object>> resultado = clientes.stream()
            .map(c -> (Map<String, Object>) (Map<?, ?>) Map.of(
                "idCliente", c.getId(),
                "nombre", c.getNombre(),
                "apellido", c.getApellido(),
                "email", c.getEmail(),
                "telefono", c.getTelefono()
            ))
            .toList();
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMINISTRADOR')")
    public ResponseEntity<Map<String, Object>> obtenerCliente(@PathVariable Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        Map<String, Object> resultado = Map.of(
            "idCliente", cliente.getId(),
            "nombre", cliente.getNombre(),
            "apellido", cliente.getApellido(),
            "email", cliente.getEmail(),
            "telefono", cliente.getTelefono()
        );
        return ResponseEntity.ok(resultado);
    }
}
