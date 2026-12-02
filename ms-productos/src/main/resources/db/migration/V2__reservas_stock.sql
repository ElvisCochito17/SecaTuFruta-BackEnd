CREATE TABLE IF NOT EXISTS reservas_stock (
    clave VARCHAR(36) PRIMARY KEY,
    firma TEXT NOT NULL,
    total INT NOT NULL,
    detalle VARCHAR(1000) NOT NULL,
    liberada BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS reservas_stock_items (
    clave VARCHAR(36) NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (clave, producto_id),
    FOREIGN KEY (clave) REFERENCES reservas_stock(clave)
) ENGINE=InnoDB;
