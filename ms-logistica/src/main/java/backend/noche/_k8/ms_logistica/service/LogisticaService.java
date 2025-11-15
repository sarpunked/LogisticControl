package backend.noche._k8.ms_logistica.service;

import backend.noche._k8.ms_logistica.client.GoogleMapsClient;
import backend.noche._k8.ms_logistica.dto.CrearSolicitudRequest;
import backend.noche._k8.ms_logistica.dto.CrearSolicitudResponse;
import backend.noche._k8.ms_logistica.dto.GoogleMapsResponseDTO;
import backend.noche._k8.ms_logistica.entidades.*;
import backend.noche._k8.ms_logistica.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogisticaService {

    private final ClienteRepository clienteRepo;
    private final ContenedorRepository contenedorRepo;
    private final UbicacionRepository ubicacionRepo;
    private final EstadoSolicitudRepository estadoSolicitudRepo;
    private final SolicitudRepository solicitudRepo;
    private final RutaRepository rutaRepo;
    private final TramoRepository tramoRepo;

    private final GoogleMapsClient googleClient;

    /**
     * Caso de uso principal:
     * Crea una solicitud completa (cliente, contenedor, ubicaciones, solicitud, ruta, tramo)
     */
    @Transactional
    public CrearSolicitudResponse crearSolicitud(CrearSolicitudRequest dto) {

        // ---------------------------
        // 1. CREAR CLIENTE
        // ---------------------------
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.getCliente().getNombre());
        cliente.setApellido(dto.getCliente().getApellido());
        cliente.setEmail(dto.getCliente().getEmail());
        cliente.setTelefono(dto.getCliente().getTelefono());
        clienteRepo.save(cliente);


        // ---------------------------
        // 2. CREAR CONTENEDOR
        // ---------------------------
        Contenedor cont = new Contenedor();
        cont.setCliente(cliente);
        cont.setPesoKg(dto.getContenedor().getPesoKg());
        cont.setVolumenM3(dto.getContenedor().getVolumenM3());
        cont.setEstadoTracking("CREADO");
        contenedorRepo.save(cont);


        // ---------------------------
        // 3. CREAR UBICACIONES
        // ---------------------------
        Ubicacion origen = new Ubicacion();
        origen.setDireccion(dto.getOrigen().getDireccion());
        origen.setLat(dto.getOrigen().getLat());
        origen.setLng(dto.getOrigen().getLng());
        ubicacionRepo.save(origen);

        Ubicacion destino = new Ubicacion();
        destino.setDireccion(dto.getDestino().getDireccion());
        destino.setLat(dto.getDestino().getLat());
        destino.setLng(dto.getDestino().getLng());
        ubicacionRepo.save(destino);


        // ---------------------------
        // 4. OBTENER DISTANCIA Y TIEMPO (GOOGLE MAPS)
        // ---------------------------
        GoogleMapsResponseDTO google = googleClient.obtenerDistancia(
                origen.getDireccion(),
                destino.getDireccion()
        );

        BigDecimal distanciaKm = BigDecimal.valueOf(google.getDistanciaKm());
        BigDecimal tiempoHoras = BigDecimal.valueOf(google.getTiempoSegundos() / 3600.0);


        // ---------------------------
        // 5. BUSCAR ESTADO "PENDIENTE"
        // ---------------------------
        EstadoSolicitud estadoPendiente =
                estadoSolicitudRepo.findByCodigo("PENDIENTE")
                        .orElseThrow(() ->
                                new RuntimeException("Debe existir un estado PENDIENTE en la tabla ESTADO_SOLICITUD"));

        // ---------------------------
        // 6. CREAR SOLICITUD
        // ---------------------------
        Solicitud solicitud = new Solicitud();
        solicitud.setCliente(cliente);
        solicitud.setContenedor(cont);
        solicitud.setOrigen(origen);
        solicitud.setDestino(destino);
        solicitud.setEstado(estadoPendiente);
        solicitud.setCostoEstimado(BigDecimal.ZERO);
        solicitud.setTiempoEstimadoHs(tiempoHoras);
        solicitud.setFechaCreacion(LocalDateTime.now());
        solicitudRepo.save(solicitud);


        // ---------------------------
        // 7. CREAR RUTA
        // ---------------------------
        Ruta ruta = new Ruta();
        ruta.setSolicitud(solicitud);
        ruta.setCantTramos(1);
        ruta.setCantDepositos(0);
        rutaRepo.save(ruta);


        // ---------------------------
        // 8. CREAR TRAMO ÚNICO
        // ---------------------------
        Tramo tramo = new Tramo();
        tramo.setRuta(ruta);
        tramo.setOrden(1);
        tramo.setOrigen(origen);
        tramo.setDestino(destino);
        tramo.setDistKm(distanciaKm);
        tramo.setTiempoAproxHs(tiempoHoras);
        tramoRepo.save(tramo);


        // ---------------------------
        // 9. ARMAR RESPUESTA
        // ---------------------------
        CrearSolicitudResponse resp = new CrearSolicitudResponse();
        resp.setIdSolicitud(solicitud.getId());
        resp.setCostoEstimado(solicitud.getCostoEstimado());
        resp.setTiempoEstimadoHs(solicitud.getTiempoEstimadoHs());

        CrearSolicitudResponse.RutaDTO rutaDTO = new CrearSolicitudResponse.RutaDTO();
        rutaDTO.setIdRuta(ruta.getId());
        rutaDTO.setCantTramos(1);
        resp.setRuta(rutaDTO);

        return resp;
    }
}
