package backend.mspedidos.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String clienteCorreo;
    private String fecha;

    @Column(length = 1000)
    private String detalle;

    private Integer total;
    private String estado;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(name = "clave_solicitud", length = 36, unique = true)
    private String claveSolicitud;

    public Pedido(Long id, String clienteCorreo, String fecha, String detalle, Integer total, String estado) {
        this(id, clienteCorreo, fecha, detalle, total, estado, null);
    }
}
