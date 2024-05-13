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

CREATE TABLE IF NOT EXISTS users(
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number INTEGER,
    address VARCHAR(255),
    fk_neighborhood INTEGER,
    id_user SERIAL,
    password VARCHAR(255),
    is_chef boolean,

    PRIMARY KEY (id_user),
    FOREIGN KEY (fk_neighborhood) references neighborhood
);

CREATE TABLE IF NOT EXISTS chef (
    id_chef         INTEGER,
    address         VARCHAR(255),
    fk_neighborhood INTEGER,
    description     TEXT,
    fk_image        INTEGER,

    PRIMARY KEY (id_chef),
    FOREIGN KEY (id_chef) references users (id_user),
    FOREIGN KEY (fk_neighborhood) references neighborhood(id_neighborhood),
    FOREIGN KEY (fk_image) references image (id_image)
);

CREATE TABLE IF NOT EXISTS dish (
    id_dish SERIAL,
    name VARCHAR(255),
    description TEXT,
    stock INTEGER,
    status BOOLEAN,
    price FLOAT,
    fk_step INTEGER,
    fk_category INTEGER,
    fk_image INTEGER,
    fk_user INTEGER,
    deleted BOOLEAN,

    PRIMARY KEY (id_dish),
    FOREIGN KEY (fk_step) references step (id_step),
    FOREIGN KEY (fk_category) references category(id_category),
    FOREIGN KEY (fk_image) references image (id_image),
    FOREIGN KEY (fk_user) references users (id_user)
);


CREATE TABLE IF NOT EXISTS orders (
    id_order SERIAL,
    fk_user INTEGER,
    date TIMESTAMP,
    fk_chef INTEGER,
    fk_code_payment INTEGER,

    PRIMARY KEY (id_order),
    FOREIGN KEY (fk_user) references users (id_user),
    FOREIGN KEY (fk_chef) references chef (id_chef)
    /*falta fk_code_payment?*/
);

CREATE TABLE IF NOT EXISTS order_detail (
    id_order INTEGER,
    id_dish INTEGER,
    quantity INTEGER,

    PRIMARY KEY (id_order, id_dish),
    FOREIGN KEY(id_order) references orders(id_order),
    FOREIGN KEY(id_dish) references dish(id_dish)
);

CREATE TABLE IF NOT EXISTS order_status (
    code INTEGER,
    status VARCHAR(64),

    PRIMARY KEY(code)
);
/*
INSERT INTO order_status (code, status)
SELECT * FROM (VALUES
                   ('Pendiente de confirmación'),
                   ('Rechazado'),
                   ('Pendiente de pago'),
                   ('Pago realizado'),
                   ('Listo para retirar')
              ) AS data(code, status)
WHERE (code, status) NOT IN (SELECT code, status FROM order_status);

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

 */