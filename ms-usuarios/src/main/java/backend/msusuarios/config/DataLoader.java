package backend.msusuarios.config;

import backend.msusuarios.model.Usuario;
import backend.msusuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner initUsuarios(UsuarioRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Usuario("ana@correo.cl", "Ana Torres", "123456", "+56 9 1234 5678", "Santiago, RM", "CLIENTE"));
                repo.save(new Usuario("admin@oyl.cl", "Administrador OYL", "admin123", "+56 9 9999 0000", "Alonso de Ovalle 1586", "ADMINISTRADOR"));
            }
        };
    }
}