package backend.msusuarios.controller;

import backend.msusuarios.dto.ActualizarUsuarioRequest;
import backend.msusuarios.dto.LoginRequest;
import backend.msusuarios.model.Usuario;
import backend.msusuarios.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping("/auth/login")
    public ResponseEntity<Usuario> login(@RequestBody LoginRequest request) {
        return usuarioService.autenticar(request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/auth/registro")
    public ResponseEntity<Usuario> registro(@RequestBody Usuario nuevo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(nuevo));
    }

    @PutMapping("/usuarios/{correo}")
    public ResponseEntity<Usuario> actualizarPerfil(
            @PathVariable String correo,
            @RequestBody ActualizarUsuarioRequest datos) {
        return usuarioService.actualizarPerfil(correo, datos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}