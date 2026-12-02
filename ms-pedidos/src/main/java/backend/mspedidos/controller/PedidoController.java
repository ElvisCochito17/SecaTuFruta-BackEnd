package backend.mspedidos.controller;

import backend.mspedidos.dto.ActualizarEstadoPedidoRequest;
import backend.mspedidos.dto.CrearPedidoRequest;
import backend.mspedidos.model.Pedido;
import backend.mspedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<Pedido> crearPedido(@RequestBody CrearPedidoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearPedido(req));
    }

    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/cliente/{correo}")
    public List<Pedido> listarPorCliente(@PathVariable String correo) {
        return pedidoService.listarPorCliente(correo);
    }

    @RequestMapping(value = "/{id}/estado", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<Pedido> actualizarEstado(
            @PathVariable Long id,
            @RequestBody ActualizarEstadoPedidoRequest body) {
        return pedidoService.actualizarEstado(id, body.getNuevoEstado())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}