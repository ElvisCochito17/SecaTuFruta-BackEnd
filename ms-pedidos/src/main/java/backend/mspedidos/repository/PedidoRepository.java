package backend.mspedidos.repository;

import backend.mspedidos.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteCorreoOrderByIdDesc(String clienteCorreo);
    List<Pedido> findAllByOrderByIdDesc();
    java.util.Optional<Pedido> findByClaveSolicitud(String claveSolicitud);
}
