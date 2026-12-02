package backend.mspedidos.service;

import backend.mspedidos.dto.CrearPedidoRequest;
import backend.mspedidos.model.Pedido;
import backend.mspedidos.repository.PedidoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    @PersistenceContext private EntityManager em;
    @Value("${oyl.productos.url:http://localhost:8082}") private String productosUrl;
    private final RestClient productos = construirCliente();
    private static RestClient construirCliente() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(4000);
        factory.setReadTimeout(6000);
        return RestClient.builder().requestFactory(factory).build();
    }
    public record ItemReserva(Long productoId, Integer precioUnitario, Integer cantidad) {}
    public record ReservaRequest(String clave, List<ItemReserva> items, Integer total) {}
    public record ReservaResponse(int total, String detalle) {}
    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
    private ResponseStatusException errorRemoto(RestClientException e) {
        if (e instanceof RestClientResponseException r) {
            int codigo = r.getStatusCode().value();
            if (codigo == 400) return error(HttpStatus.BAD_REQUEST,"Carrito inválido");
            if (codigo == 409 || codigo == 404) return error(HttpStatus.CONFLICT,"No se pudo reservar o devolver el stock");
        }
        return error(HttpStatus.SERVICE_UNAVAILABLE,"Servicio de inventario no disponible");
    }
    @Transactional
    public Pedido crearPedido(CrearPedidoRequest req) {
        if (req.getClienteCorreo() == null || req.getClienteCorreo().isBlank() || req.getItems() == null || req.getItems().isEmpty() || req.getTotal() == null)
            throw error(HttpStatus.BAD_REQUEST,"Pedido inválido");
        String clave = req.getClaveSolicitud() == null ? UUID.randomUUID().toString() : req.getClaveSolicitud();
        try { if (!UUID.fromString(clave).toString().equals(clave)) throw new IllegalArgumentException(); }
        catch (IllegalArgumentException e) { throw error(HttpStatus.BAD_REQUEST,"Clave inválida"); }
        Optional<Pedido> existente = pedidoRepository.findByClaveSolicitud(clave);
        if (existente.isPresent()) {
            Pedido previo = existente.get();
            if (!previo.getClienteCorreo().equals(req.getClienteCorreo()) || !Objects.equals(previo.getTotal(), req.getTotal()) || "Cancelado".equals(previo.getEstado()))
                throw error(HttpStatus.CONFLICT,"Solicitud incompatible");
            return previo;
        }
        ReservaResponse reserva;
        try {
            List<ItemReserva> items = req.getItems().stream()
                .map(i -> {
                    if (i == null) throw error(HttpStatus.BAD_REQUEST,"Artículo inválido");
                    return new ItemReserva(i.getProductoId(),i.getPrecioUnitario(),i.getCantidad());
                }).toList();
            reserva = productos.post().uri(productosUrl + "/interno/reservas-stock")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ReservaRequest(clave, items, req.getTotal()))
                .retrieve().body(ReservaResponse.class);
        } catch (RestClientException e) { throw errorRemoto(e); }
        if (reserva == null) throw error(HttpStatus.SERVICE_UNAVAILABLE,"Respuesta de inventario incompleta");
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        // Si se pierde la respuesta o falla la escritura, el mismo identificador permite reintentar sin reservar dos veces.
        return pedidoRepository.saveAndFlush(new Pedido(null, req.getClienteCorreo(), fecha, reserva.detalle(), reserva.total(), "Pendiente de Validación", clave));
    }
    public List<Pedido> listarTodos() { return pedidoRepository.findAllByOrderByIdDesc(); }
    public List<Pedido> listarPorCliente(String correo) { return pedidoRepository.findByClienteCorreoOrderByIdDesc(correo); }
    @Transactional
    public Optional<Pedido> actualizarEstado(Long id, String nuevoEstado) {
        Pedido p = em.find(Pedido.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (p == null) return Optional.empty();
        if (Objects.equals(p.getEstado(),nuevoEstado)) return Optional.of(p);
        String siguiente = switch (p.getEstado()) {
            case "Pendiente de Validación" -> "Confirmado";
            case "Confirmado" -> "Preparado";
            case "Preparado" -> "Entregado";
            default -> "";
        };
        if (siguiente.isEmpty() || (!siguiente.equals(nuevoEstado) && !"Cancelado".equals(nuevoEstado)))
            throw error(HttpStatus.CONFLICT,"Transición de estado inválida");
        if ("Cancelado".equals(nuevoEstado) && p.getClaveSolicitud() != null) {
            try { productos.delete().uri(productosUrl + "/interno/reservas-stock/{clave}", p.getClaveSolicitud()).retrieve().toBodilessEntity(); }
            catch (RestClientException e) { throw errorRemoto(e); }
        }
        // Los pedidos antiguos no tenían reserva: no se inventan unidades al cancelarlos.
        p.setEstado(nuevoEstado);
        return Optional.of(pedidoRepository.saveAndFlush(p));
    }
}
