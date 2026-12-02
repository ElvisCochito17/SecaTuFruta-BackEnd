package backend.msusuarios.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios_backup")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioBackup {
    @Id
    private String correo;
    private String nombre;
    private String password;
    private String telefono;
    private String direccion;
    private String rol;
}