CREATE TABLE IF NOT EXISTS pedidos (
                                       id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                       cliente_correo VARCHAR(255),
    fecha VARCHAR(255),
    detalle VARCHAR(255),
    total INT,
    estado VARCHAR(255)
    );

INSERT IGNORE INTO pedidos (id, cliente_correo, fecha, detalle, total, estado) VALUES
(1, 'ana@correo.cl', '22/11/2026 12:00', '1x Almendras Naturales, 1x Mix Energético Premium', 8980, 'Pendiente de Validación');