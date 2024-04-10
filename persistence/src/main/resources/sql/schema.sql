CREATE TABLE IF NOT EXISTS image (
    id_image SERIAL,
    bytes BYTEA NOT NULL,

    PRIMARY KEY(id_image)
);


CREATE TABLE IF NOT EXISTS neighborhood (
    id_neighborhood  SERIAL,
    name VARCHAR (64) UNIQUE NOT NULL,

    PRIMARY KEY (id_neighborhood)
);

CREATE TABLE IF NOT EXISTS step (
    id_step  SERIAL,
    name VARCHAR (64) UNIQUE NOT NULL,

    PRIMARY KEY (id_step)
);

CREATE TABLE IF NOT EXISTS category (
    id_category  SERIAL,
    name VARCHAR (64) UNIQUE NOT NULL,

    PRIMARY KEY (id_category)
);
CREATE TABLE IF NOT EXISTS users (
    dni INTEGER,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    phone_number INTEGER,
    address VARCHAR(255),
    fk_neighborhood INTEGER,

    FOREIGN KEY (fk_neighborhood) REFERENCES neighborhood(id_neighborhood),
    PRIMARY KEY (dni)
    );

CREATE TABLE IF NOT EXISTS dish (
    id_dish SERIAL,
    name VARCHAR(255),
    description TEXT,
    stock INTEGER,
    status BOOLEAN,
    price FLOAT,
    phone VARCHAR (16),
    mail VARCHAR (128),
    dni INTEGER,
    fk_step INTEGER,
    fk_category INTEGER,
    fk_image INTEGER,
    fk_neighborhood INTEGER,


    FOREIGN KEY (fk_step) REFERENCES step(id_step),
    FOREIGN KEY (fk_image) REFERENCES image(id_image),
    FOREIGN KEY (fk_neighborhood) REFERENCES neighborhood(id_neighborhood) ,
    FOREIGN KEY (fk_category) REFERENCES category(id_category),
    FOREIGN KEY (dni) REFERENCES users(dni),
    PRIMARY KEY (id_dish)

);

/*
CREATE TABLE IF NOT EXISTS usuario (
    dni INTEGER,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    mail VARCHAR(255) UNIQUE,
    telefono INTEGER,
    direccion VARCHAR(255),
    fkBarrio INTEGER,

    FOREIGN KEY (fkBarrio) REFERENCES barrio(id),
    PRIMARY KEY (dni)
);

CREATE TABLE IF NOT EXISTS pedidos(
    pedido_id SERIAL,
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
*/

INSERT INTO neighborhood (name)
SELECT name
FROM (VALUES
          ('Belgrano'),('Boedo'),('Caballito'),('Chacarita'),('Coghlan'),('Colegiales'),('Constitucion'),('Flores'),('Floresta'),('La Boca'),('Paternal'),('Liniers'),('Mataderos'),('Monte Castro'),('Monserrat'),('Nueva Pompeya'),('Nuñez'),('Palermo'),('Parque Avellaneda'),('Parque Chacabuco'),('Parque Chas'),('Parque Patricios'),('Puerto Madero'),('Recoleta'),('Retiro'),('Saavedra'),('San Cristobal'),('San Nicolas'),('San Telmo'),('Velez Sarsfield'),('Villa del Parque'),('Villa Devoto'),('Villa general Mitre'),('Villa Lugano'),('Villa Luro'),('Villa Ortuzar'),('Villa Pueyrredon'),('Villa Real'),('Villa Riachuelo'),('Versalles'),('Villa Crespo'),('Villa Santa Rita'),('Villa Soldati'),('Villa Urquiza'),('Agronomia'),('Almagro'),('Balvanera'),('Barracas')
     ) AS names (name)
WHERE NOT EXISTS (
    SELECT 1
    FROM neighborhood
    WHERE neighborhood.name = names.name
);

INSERT INTO category (name)
SELECT name
FROM (VALUES
    ('Milanesas'), ('Sandwich'), ('Pastas'), ('Pizza'), ('Sushi'), ('Tarta'), ('Empanadas'), ('Carnes'), ('Ensaladas'), ('Pescados'), ('Sopas'), ('Pollo'), ('Vegetariano'), ('Celíaco'),('Mexicana'), ('Asiática'), ('Otros')
     ) AS names (name)
WHERE NOT EXISTS (
    SELECT 1
    FROM category
    WHERE category.name = names.name
);

INSERT INTO step (name)
SELECT name
FROM (VALUES
          ('Entrada'), ('Plato Principal'), ('Postre')
     ) AS names (name)
WHERE NOT EXISTS (
    SELECT 1
    FROM step
    WHERE step.name = names.name
);