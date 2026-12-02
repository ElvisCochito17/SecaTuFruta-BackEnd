package backend.mspedidos.dto;

import lombok.Data;
import java.util.List;

@Data
public class CrearPedidoRequest {
    private String clienteCorreo;
    private List<ItemPedidoDto> items;
    private Integer total;
    private String estado;
    private String claveSolicitud;

    @Data
    public static class ItemPedidoDto {
        private Long productoId;
        private String nombreProducto;
        private Integer precioUnitario;
        private Integer cantidad;
    }
}
