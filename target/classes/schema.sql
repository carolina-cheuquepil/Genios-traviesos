-- ============================================================
-- Sistema de Tarjeta Prepago - Casino Colegio Genios Traviesos
-- Esquema de base de datos SQLite
-- ============================================================

CREATE TABLE IF NOT EXISTS estudiante (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    rut             TEXT    UNIQUE NOT NULL,
    qr_token        TEXT    UNIQUE NOT NULL,
    nombre          TEXT    NOT NULL,
    apellido        TEXT    NOT NULL,
    curso           TEXT    NOT NULL,
    saldo_general   INTEGER NOT NULL DEFAULT 0,
    saldo_almuerzos INTEGER NOT NULL DEFAULT 0,
    activo          INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS producto (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo     TEXT    UNIQUE NOT NULL,
    nombre     TEXT    NOT NULL,
    categoria  TEXT    NOT NULL,
    precio     INTEGER NOT NULL,
    stock      INTEGER NOT NULL DEFAULT 100,
    activo     INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS transaccion (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    estudiante_id INTEGER NOT NULL,
    fecha         TEXT    NOT NULL,
    tipo_pago     TEXT    NOT NULL,
    total         INTEGER NOT NULL,
    FOREIGN KEY (estudiante_id) REFERENCES estudiante(id)
);

CREATE TABLE IF NOT EXISTS detalle_transaccion (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    transaccion_id   INTEGER NOT NULL,
    producto_id      INTEGER NOT NULL,
    cantidad         INTEGER NOT NULL,
    precio_unitario  INTEGER NOT NULL,
    FOREIGN KEY (transaccion_id) REFERENCES transaccion(id),
    FOREIGN KEY (producto_id)    REFERENCES producto(id)
);

CREATE INDEX IF NOT EXISTS idx_estudiante_qr   ON estudiante(qr_token);
CREATE INDEX IF NOT EXISTS idx_estudiante_rut  ON estudiante(rut);
CREATE INDEX IF NOT EXISTS idx_producto_cod    ON producto(codigo);
CREATE INDEX IF NOT EXISTS idx_tx_estudiante   ON transaccion(estudiante_id);
CREATE INDEX IF NOT EXISTS idx_tx_fecha        ON transaccion(fecha);
