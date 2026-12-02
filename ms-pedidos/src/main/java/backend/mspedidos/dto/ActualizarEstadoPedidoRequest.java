package backend.mspedidos.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class ActualizarEstadoPedidoRequest {
    @JsonAlias({"estado", "nuevo_estado"})
    private String nuevoEstado;
}