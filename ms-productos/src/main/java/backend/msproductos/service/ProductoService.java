package backend.msproductos.service;

import backend.msproductos.dto.ProductoRequest;
import backend.msproductos.model.Producto;
import backend.msproductos.model.Sucursal;
import backend.msproductos.repository.ProductoRepository;
import backend.msproductos.repository.SucursalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final SucursalRepository sucursalRepository;

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Producto crearProducto(Producto producto) {
        producto.setId(null);
        return productoRepository.save(producto);
    }

    public Producto crearProducto(ProductoRequest request) {
        Producto nuevo = new Producto();
        nuevo.setNombre(request.getNombre());
        nuevo.setCategoria(request.getCategoria());
        nuevo.setPrecio(request.getPrecio());
        nuevo.setStock(request.getStock());
        nuevo.setFormato(request.getFormato());
        nuevo.setCodigoQr(request.getCodigoQr());
        nuevo.setImagenUri(request.getImagenUri());
        return productoRepository.save(nuevo);
    }

    public Optional<Producto> actualizarProducto(Long id, ProductoRequest request) {
        return productoRepository.findById(id).map(existente -> {
            if (request.getNombre() != null) existente.setNombre(request.getNombre());
            if (request.getCategoria() != null) existente.setCategoria(request.getCategoria());
            if (request.getFormato() != null) existente.setFormato(request.getFormato());
            if (request.getPrecio() != null) existente.setPrecio(request.getPrecio());
            if (request.getStock() != null) existente.setStock(request.getStock());
            if (request.getCodigoQr() != null) existente.setCodigoQr(request.getCodigoQr());
            if (request.getImagenUri() != null) existente.setImagenUri(request.getImagenUri());
            return productoRepository.save(existente);
        });
    }
    public boolean eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            return false;
        }
        productoRepository.deleteById(id);
        return true;
    }

    public List<Sucursal> listarSucursales() {
        return sucursalRepository.findAll();
    }
}