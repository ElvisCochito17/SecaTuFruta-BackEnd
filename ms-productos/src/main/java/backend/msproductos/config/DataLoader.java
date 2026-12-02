package backend.msproductos.config;

import backend.msproductos.model.Producto;
import backend.msproductos.model.Sucursal;
import backend.msproductos.repository.ProductoRepository;
import backend.msproductos.repository.SucursalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner initProductosYSucursales(ProductoRepository prodRepo, SucursalRepository sucRepo) {
        return args -> {
            if (prodRepo.count() == 0) {
                prodRepo.save(new Producto(null, "Almendras Naturales", "Frutos secos", 2990, 25, "250 gr", "QR-ALM-01", ""));
                prodRepo.save(new Producto(null, "Nueces Mariposa", "Frutos secos", 3490, 18, "250 gr", "QR-NUE-02", ""));
                prodRepo.save(new Producto(null, "Maní Salado Tostado", "Frutos secos", 1590, 40, "250 gr", "QR-MAN-03", ""));
                prodRepo.save(new Producto(null, "Semillas de Chía", "Semillas", 2290, 30, "250 gr", "QR-CHI-04", ""));
                prodRepo.save(new Producto(null, "Cranberries Deshidratados", "Deshidratados", 2790, 20, "250 gr", "QR-CRA-05", ""));
            }
            if (sucRepo.count() == 0) {
                sucRepo.save(new Sucursal(null, "OYL Casa Matriz • Centro", "Tienda", "Alonso de Ovalle 1586, Santiago", "Lun–Sáb 09:00–20:00", -33.4489, -70.6542, "A pasos de Metro Moneda. Estacionamiento por calle San Diego."));
                sucRepo.save(new Sucursal(null, "OYL Punto Retiro • Providencia", "Punto de retiro", "Av. Providencia 1244, Providencia", "Lun–Dom 10:00–20:30", -33.4254, -70.6164, "Galería Suiza Local 12. Retiro express con código QR."));
            }
        };
    }
}