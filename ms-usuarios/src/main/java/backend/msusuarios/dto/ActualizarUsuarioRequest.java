package backend.msusuarios.dto;

import lombok.Data;

@Data
public class ActualizarUsuarioRequest {
    private String nombre;
    private String telefono;
    private String direccion;
}