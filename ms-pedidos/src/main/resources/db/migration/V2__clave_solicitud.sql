ALTER TABLE pedidos ADD COLUMN clave_solicitud VARCHAR(36) NULL;
CREATE UNIQUE INDEX uk_pedidos_clave_solicitud ON pedidos(clave_solicitud);
