CREATE TABLE IF NOT EXISTS meseros (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    telefono VARCHAR(20),
    email VARCHAR(100),
    turno VARCHAR(20) NOT NULL CHECK (turno IN ('mañana', 'tarde', 'noche')),
    activo BOOLEAN DEFAULT TRUE,
    fecha_alta TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS mesas (
    id SERIAL PRIMARY KEY,
    numero INT NOT NULL UNIQUE,
    capacidad INT NOT NULL DEFAULT 4,
    estado VARCHAR(20) NOT NULL DEFAULT 'libre' CHECK (estado IN ('libre', 'ocupada', 'reservada')),
    ubicacion VARCHAR(50)
);
CREATE TABLE IF NOT EXISTS mesero_mesa (
    mesero_id INT NOT NULL REFERENCES meseros(id) ON DELETE CASCADE,
    mesa_id INT NOT NULL REFERENCES mesas(id) ON DELETE CASCADE,
    fecha_asignacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (mesero_id, mesa_id)
);
CREATE TABLE IF NOT EXISTS clientes (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    email VARCHAR(100)
);
CREATE TABLE IF NOT EXISTS productos (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    categoria VARCHAR(50),
    disponible BOOLEAN DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS pedidos (
    id SERIAL PRIMARY KEY,
    mesa_id INT NOT NULL REFERENCES mesas(id),
    mesero_id INT NOT NULL REFERENCES meseros(id),
    cliente_id INT REFERENCES clientes(id),
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) DEFAULT 'pendiente' CHECK (estado IN ('pendiente', 'preparando', 'servido', 'cancelado', 'pagado')),
    total DECIMAL(10,2) DEFAULT 0.00
);
CREATE TABLE IF NOT EXISTS detalle_pedido (
    id SERIAL PRIMARY KEY,
    pedido_id INT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id INT NOT NULL REFERENCES productos(id),
    cantidad INT NOT NULL DEFAULT 1 CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) GENERATED ALWAYS AS (cantidad * precio_unitario) STORED
);
CREATE INDEX IF NOT EXISTS idx_meseros_activo ON meseros(activo);
CREATE INDEX IF NOT EXISTS idx_meseros_turno ON meseros(turno);
CREATE INDEX IF NOT EXISTS idx_pedidos_mesa ON pedidos(mesa_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_mesero ON pedidos(mesero_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_fecha ON pedidos(fecha);

INSERT INTO meseros(nombre, apellido, telefono, email, turno) VALUES
('Ana','López','9621111111','ana@rest.com','mañana'),
('Luis','Pérez','9622222222','luis@rest.com','tarde')
ON CONFLICT DO NOTHING;
INSERT INTO mesas(numero, capacidad, estado, ubicacion) VALUES
(1,4,'libre','interior'),(2,2,'libre','terraza'),(3,6,'reservada','interior')
ON CONFLICT (numero) DO NOTHING;
INSERT INTO clientes(nombre, telefono, email) VALUES
('Cliente mostrador','9623333333','cliente@correo.com')
ON CONFLICT DO NOTHING;
INSERT INTO productos(nombre, descripcion, precio, categoria) VALUES
('Tacos','Orden de tacos',75.00,'plato_fuerte'),
('Agua fresca','Bebida natural',25.00,'bebida'),
('Flan','Postre de la casa',35.00,'postre')
ON CONFLICT DO NOTHING;
