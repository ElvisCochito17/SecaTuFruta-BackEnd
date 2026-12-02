package backend.msproductos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequest {
    private String nombre;
    private String categoria;
    private Integer precio;
    private Integer stock;
    private String formato;
    private String codigoQr;
    private String imagenUri;
}