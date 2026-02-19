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
    id_step  INTEGER,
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
    id_user SERIAL,
    password VARCHAR(255),
    is_chef boolean,
    language VARCHAR(25) NOT NULL DEFAULT 'es',

    PRIMARY KEY (id_user)
);

CREATE TABLE IF NOT EXISTS chef (
    id_chef         INTEGER,
    address         VARCHAR(255),
    fk_neighborhood INTEGER,
    description     TEXT,
    fk_image        INTEGER,
    cash            BOOLEAN,
    transfer        BOOLEAN,
    cbu             VARCHAR(255),
    rating          FLOAT,
    ratingqty       INTEGER,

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

CREATE TABLE IF NOT EXISTS order_status (
    code INTEGER,
    status VARCHAR(64),

    PRIMARY KEY(code)
);

CREATE TABLE IF NOT EXISTS orders (
    id_order SERIAL,
    fk_user INTEGER,
    date TIMESTAMP,
    fk_chef INTEGER,
    fk_code_payment INTEGER,
    fk_method_payment INTEGER,
    paid BOOLEAN,
    confirmed BOOLEAN,
    fk_image_payment INTEGER,
    rated BOOLEAN,


    PRIMARY KEY (id_order),
    FOREIGN KEY (fk_user) references users (id_user),
    FOREIGN KEY (fk_chef) references chef (id_chef),
    FOREIGN KEY (fk_code_payment) references order_status(code)
);

CREATE TABLE IF NOT EXISTS order_detail (
    id_order INTEGER,
    id_dish INTEGER,
    quantity INTEGER,

    PRIMARY KEY (id_order, id_dish),
    FOREIGN KEY(id_order) references orders(id_order),
    FOREIGN KEY(id_dish) references dish(id_dish)
);

CREATE TABLE reviews (
    reviewid SERIAL PRIMARY KEY,
    comment TEXT,
    rating INTEGER NOT NULL,
    fk_chef INTEGER NOT NULL,
    fk_user INTEGER NOT NULL,
    date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chef FOREIGN KEY (fk_chef) REFERENCES chef(id_chef),
    CONSTRAINT fk_user FOREIGN KEY (fk_user) REFERENCES users(id_user)
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(255) UNIQUE NOT NULL,
    user_id INTEGER NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id) REFERENCES users(id_user) ON DELETE CASCADE
);