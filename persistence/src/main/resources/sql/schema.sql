CREATE TABLE IF NOT EXISTS users (
    userid SERIAL,
    username VARCHAR(255) NOT NULL UNIQUE,

    PRIMARY KEY(userid)
);

CREATE TABLE IF NOT EXISTS usuario (
    dni INTEGER,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    mail VARCHAR(255),
    telefono INTEGER,
    direccion VARCHAR(255),
    barrio VARCHAR(30),

    PRIMARY KEY (dni)
);

CREATE TABLE IF NOT EXISTS plato (
    plato_id SERIAL PRIMARY KEY,
    nombre VARCHAR(255),
    dni INTEGER,
    categoria VARCHAR(255),
    descripcion TEXT,
    stock INTEGER,
    estado BOOLEAN,
    precio FLOAT,
    imagen BYTEA,
    paso VARCHAR(10),

    PRIMARY KEY (plato_id),
    FOREIGN KEY (dni) REFERENCES usuario(dni)
);

CREATE TABLE IF NOT EXISTS pedidos(
    pedido_id SERIAL PRIMARY KEY,
    dni INTEGER,
    fecha TIMESTAMP,
    status VARCHAR(16),
    pago VARCHAR(16),

    PRIMARY KEY (pedido_id),
    FOREIGN KEY (dni) REFERENCES usuario(dni)
);

CREATE TABLE IF NOT EXISTS detalle_pedidos(
    pedido_id INTEGER,
    plato_id INTEGER,
    cantidad INTEGER,

    PRIMARY KEY(pedido_id, plato_id),
    FOREIGN KEY(pedido_id) REFERENCES pedidos(pedido_id),
    FOREIGN KEY(plato_id) REFERENCES plato(plato_id)
);

CREATE TABLE IF NOT EXISTS menu (
    dni INTEGER,
    cod_dia INTEGER,
    plato_id INTEGER,

    PRIMARY KEY (DNI, cod_dia, plato_id),
    FOREIGN KEY (plato_id) REFERENCES plato(plato_id),
    FOREIGN KEY (dni) REFERENCES usuario(dni)
);