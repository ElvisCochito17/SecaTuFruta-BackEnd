CREATE TABLE IF NOT EXISTS usuarios (
                                        correo VARCHAR(255) NOT NULL PRIMARY KEY,
    nombre VARCHAR(255),
    password VARCHAR(255),
    telefono VARCHAR(255),
    direccion VARCHAR(255),
    rol VARCHAR(255)
    );

CREATE TABLE IF NOT EXISTS usuarios_backup (
                                               correo VARCHAR(255),
    nombre VARCHAR(255),
    password VARCHAR(255),
    telefono VARCHAR(255),
    direccion VARCHAR(255),
    rol VARCHAR(255)
    );

DROP TRIGGER IF EXISTS backup_usuarios_trigger;

CREATE TRIGGER backup_usuarios_trigger
    AFTER INSERT ON usuarios
    FOR EACH ROW
BEGIN
    INSERT INTO usuarios_backup (correo, nombre, password, telefono, direccion, rol)
    VALUES (NEW.correo, NEW.nombre, NEW.password, NEW.telefono, NEW.direccion, NEW.rol);
END;

INSERT IGNORE INTO usuarios (correo, nombre, password, telefono, direccion, rol) VALUES
('admin@oyl.cl', 'Administrador OYL', 'admin123', '+56911111111', 'Casa Matriz OYL, Santiago', 'ADMIN'),
('ana@correo.cl', 'Ana Pérez', '123456', '+56922222222', 'Av. Libertador Bernardo O''Higgins 1234, Santiago', 'CLIENTE');