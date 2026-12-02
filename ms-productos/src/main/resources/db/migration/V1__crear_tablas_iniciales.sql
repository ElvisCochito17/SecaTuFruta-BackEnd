CREATE TABLE IF NOT EXISTS productos (
                                         id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                         nombre VARCHAR(255),
    categoria VARCHAR(255),
    precio INT,
    stock INT,
    formato VARCHAR(255),
    codigo_qr VARCHAR(255),
    imagen_uri VARCHAR(255)
    );

CREATE TABLE IF NOT EXISTS sucursales (
                                          id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                          nombre VARCHAR(255),
    tipo VARCHAR(255),
    direccion VARCHAR(255),
    horario VARCHAR(255),
    latitud DOUBLE,
    longitud DOUBLE,
    indicaciones VARCHAR(255)
    );

INSERT IGNORE INTO productos (id, nombre, categoria, precio, stock, formato, codigo_qr, imagen_uri) VALUES
(1, 'Almendras Naturales', 'Frutos Secos', 4990, 50, '500g', 'OYL-ALM-500', ''),
(2, 'Nueces Mariposa Extra Light', 'Frutos Secos', 5490, 40, '500g', 'OYL-NUE-500', ''),
(3, 'Pistachos Tostados con Sal', 'Frutos Secos', 6990, 30, '250g', 'OYL-PIS-250', ''),
(4, 'Mix Energético Premium', 'Mix', 3990, 60, '500g', 'OYL-MIX-500', ''),
(5, 'Cranberries Deshidratados', 'Deshidratados', 3490, 45, '500g', 'OYL-CRA-500', '');

INSERT IGNORE INTO sucursales (id, nombre, tipo, direccion, horario, latitud, longitud, indicaciones) VALUES
(1, 'Casa Matriz OYL Santiago Centro', 'Tienda Principal', 'Av. Libertador Bernardo O''Higgins 1449, Santiago', 'Lun a Vie 09:00 - 19:00', -33.4445, -70.6562, 'A pasos del Metro Moneda'),
(2, 'Sucursal OYL Providencia', 'Punto de Retiro', 'Av. Providencia 2124, Providencia', 'Lun a Sáb 10:00 - 20:00', -33.4216, -70.6105, 'Salida Metro Los Leones'),
(3, 'Sucursal OYL Estación Central', 'Bodega y Retiro', 'Av. Ecuador 3650, Estación Central', 'Lun a Vie 09:00 - 18:00', -33.4521, -70.6865, 'Cerca de Metro Universidad de Santiago');