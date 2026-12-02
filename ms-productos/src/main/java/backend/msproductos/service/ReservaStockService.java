package backend.msproductos.service;

import backend.msproductos.model.Producto;
import backend.msproductos.model.ReservaStock;
import jakarta.persistence.LockModeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservaStockService {
    @PersistenceContext private EntityManager em;
    public record Item(Long productoId, Integer precioUnitario, Integer cantidad) {}
    public record Solicitud(String clave, List<Item> items, Integer total) {}
    public record Reserva(int total, String detalle) {}
    private record Linea(int precio, int cantidad) {}

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
    private void validarClave(String clave) {
        try { if (clave == null || !UUID.fromString(clave).toString().equals(clave)) throw new IllegalArgumentException(); }
        catch (IllegalArgumentException e) { throw error(HttpStatus.BAD_REQUEST, "Clave de solicitud inválida"); }
    }
    @Transactional
    public Reserva reservar(Solicitud req) {
        validarClave(req.clave());
        if (req.items() == null || req.items().isEmpty() || req.total() == null)
            throw error(HttpStatus.BAD_REQUEST, "Carrito vacío o inválido");
        Map<Long, Linea> lineas = new TreeMap<>();
        for (Item i : req.items()) {
            if (i == null || i.productoId() == null || i.productoId() <= 0 || i.cantidad() == null || i.cantidad() <= 0 || i.precioUnitario() == null || i.precioUnitario() < 0)
                throw error(HttpStatus.BAD_REQUEST, "Artículo inválido");
            Linea anterior = lineas.get(i.productoId());
            if (anterior != null && anterior.precio() != i.precioUnitario())
                throw error(HttpStatus.CONFLICT, "Precios inconsistentes");
            long cantidad = (long)i.cantidad() + (anterior == null ? 0 : anterior.cantidad());
            if (cantidad > Integer.MAX_VALUE) throw error(HttpStatus.BAD_REQUEST, "Cantidad inválida");
            lineas.put(i.productoId(), new Linea(i.precioUnitario(), (int)cantidad));
        }
        String firma = req.total() + "|" + lineas.entrySet().stream()
                .map(e -> e.getKey()+":"+e.getValue().precio()+":"+e.getValue().cantidad()).collect(Collectors.joining(";"));
        ReservaStock previa = em.find(ReservaStock.class, req.clave(), LockModeType.PESSIMISTIC_WRITE);
        if (previa != null) {
            if (!firma.equals(previa.getFirma()) || previa.isLiberada())
                throw error(HttpStatus.CONFLICT, "Reserva incompatible o cancelada");
            return new Reserva(previa.getTotal(), previa.getDetalle());
        }
        long total = 2000;
        List<String> detalles = new ArrayList<>();
        for (var e : lineas.entrySet()) {
            Long id = e.getKey(); Linea l = e.getValue();
            Producto p = em.find(Producto.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (p == null) throw error(HttpStatus.CONFLICT, "Producto no disponible");
            if (p.getPrecio() == null || p.getStock() == null || p.getPrecio() != l.precio() || p.getStock() < l.cantidad())
                throw error(HttpStatus.CONFLICT, "Stock insuficiente o precio actualizado");
            total += (long)l.precio() * l.cantidad();
            if (total > Integer.MAX_VALUE) throw error(HttpStatus.BAD_REQUEST, "Total inválido");
            detalles.add(l.cantidad()+"x "+p.getNombre());
            p.setStock(p.getStock() - l.cantidad());
        }
        String detalle = String.join(", ", detalles);
        if (total != req.total() || detalle.length() > 1000) throw error(HttpStatus.CONFLICT, "Total o detalle inválido");
        Map<Long,Integer> cantidades = new TreeMap<>();
        lineas.forEach((id, linea) -> cantidades.put(id, linea.cantidad()));
        em.persist(new ReservaStock(req.clave(), firma, (int)total, detalle, cantidades));
        em.flush();
        return new Reserva((int)total, detalle);
    }
    @Transactional
    public void liberar(String clave) {
        validarClave(clave);
        ReservaStock reserva = em.find(ReservaStock.class, clave, LockModeType.PESSIMISTIC_WRITE);
        if (reserva == null) throw error(HttpStatus.NOT_FOUND,"Reserva inexistente");
        if (reserva.isLiberada()) return;
        for (var item : new TreeMap<>(reserva.getItems()).entrySet()) {
            Producto producto = em.find(Producto.class, item.getKey(), LockModeType.PESSIMISTIC_WRITE);
            if (producto == null || producto.getStock() == null)
                throw error(HttpStatus.CONFLICT,"No se pudo devolver el stock");
            producto.setStock(Math.addExact(producto.getStock(), item.getValue()));
        }
        reserva.marcarLiberada();
    }
}
