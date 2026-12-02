package backend.msusuarios.service;

import backend.msusuarios.dto.ActualizarUsuarioRequest;
import backend.msusuarios.dto.LoginRequest;
import backend.msusuarios.model.Usuario;
import backend.msusuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Optional<Usuario> autenticar(LoginRequest request) {
        return usuarioRepository.findByCorreoAndPassword(request.getCorreo(), request.getPassword());
    }

    public Usuario registrar(Usuario nuevo) {
        if (nuevo.getRol() == null || nuevo.getRol().isBlank()) {
            nuevo.setRol("CLIENTE");
        }
        return usuarioRepository.save(nuevo);
    }

    public Optional<Usuario> actualizarPerfil(String correo, ActualizarUsuarioRequest datos) {
        return usuarioRepository.findById(correo).map(u -> {
            if (datos.getNombre() != null) u.setNombre(datos.getNombre());
            if (datos.getTelefono() != null) u.setTelefono(datos.getTelefono());
            if (datos.getDireccion() != null) u.setDireccion(datos.getDireccion());
            return usuarioRepository.save(u);
        });
    }
}