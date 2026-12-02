package backend.msproductos.controller;
import backend.msproductos.service.ReservaStockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/interno/reservas-stock")
public class ReservaStockController {
    private final ReservaStockService service;
    public ReservaStockController(ReservaStockService service) { this.service = service; }
    @PostMapping
    public ReservaStockService.Reserva reservar(@RequestBody ReservaStockService.Solicitud solicitud) { return service.reservar(solicitud); }
    @DeleteMapping("/{clave}")
    public ResponseEntity<Void> liberar(@PathVariable String clave) {
        service.liberar(clave);
        return ResponseEntity.noContent().build();
    }
}
