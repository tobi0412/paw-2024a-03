INSERT INTO order_status (code, status)
VALUES
    (1, 'Pendiente de confirmación'),
    (2, 'Rechazado'),
    (3, 'Pendiente de pago'),
    (4, 'Pago realizado'),
    (5, 'Listo para retirar');

INSERT INTO neighborhood (id_neighborhood, name)
VALUES
    (5, 'Belgrano'),(6, 'Boedo'),(7, 'Caballito'),(8, 'Chacarita'),(9, 'Coghlan'),(10, 'Colegiales'),(11, 'Constitucion'),(12, 'Flores'),(13, 'Floresta'),(14, 'La Boca'),(15, 'Paternal'),(16, 'Liniers'),(17, 'Mataderos'),(18, 'Monte Castro'),(19, 'Monserrat'),(20, 'Nueva Pompeya'),(21, 'Nuñez'),(22, 'Palermo'),(23, 'Parque Avellaneda'),(24, 'Parque Chacabuco'),(25, 'Parque Chas'),(26, 'Parque Patricios'),(27, 'Puerto Madero'),(28, 'Recoleta'),(29, 'Retiro'),(30, 'Saavedra'),(31, 'San Cristobal'),(32, 'San Nicolas'),(33, 'San Telmo'),(34, 'Velez Sarsfield'),(35, 'Villa del Parque'),(36, 'Villa Devoto'),(37,'Villa general Mitre'),( 38, 'Villa Lugano'),(39, 'Villa Luro'),(40, 'Villa Ortuzar'),(41, 'Villa Pueyrredon'),(42, 'Villa Real'),(43, 'Villa Riachuelo'),(44, 'Versalles'),(45, 'Villa Crespo'),(46, 'Villa Santa Rita'),(47, 'Villa Soldati'),(48, 'Villa Urquiza'),(49, 'Agronomia'),(50, 'Almagro'),(51, 'Balvanera'),(52, 'Barracas');

INSERT INTO category (id_category, name)
VALUES
    (5, 'Milanesas'), (6, 'Sandwich'), (7, 'Pastas'), (8, 'Pizza'), (9, 'Sushi'), (10, 'Tarta'), (11, 'Empanadas'), (12, 'Carnes'), (13, 'Ensaladas'), (14, 'Pescados'), (15, 'Sopas'), (16, 'Pollo'), (17, 'Vegetariano'), (18, 'Celíaco'),(19, 'Mexicana'), (20, 'Asiática'), (21, 'Otros');

INSERT INTO step (id_step, name)
VALUES
    (1, 'Entrada'), (2, 'Plato Principal'), (3, 'Postre');

INSERT INTO users(first_name, last_name, email, phone_number, id_user, password, is_chef, language) values
    ('User', 'Test', 'u@test.com', 44444444, 4, '1234', false, 'en'),
    ('User2', 'Test2', 'u2@test2.com', 55555555, 2,'1234', false, 'en');

INSERT INTO image(id_image, bytes) values
    (1, 'bytes1');

INSERT INTO chef(id_chef, address, fk_neighborhood, description, fk_image, cash, transfer, cbu, rating, ratingqty) values
    (4, 'ADDRESS', 5, 'DESCRIPTION', 1, true, true, '1234567890123456789012', 0, 0);

INSERT INTO review(reviewid, comment, rating, fk_chef, fk_user, date) values
    (1, 'Excelente', 5, 4, 2, '2024-01-01 00:00:00');

INSERT INTO dish(id_dish, name, description, stock, status, price, fk_step,  fk_category, fk_image, fk_user, deleted) values
    (1, 'Dish1', 'Description1', 10, true, 100, 1, 5, 1, 4, false),
    (2, 'Dish2', 'Description2', 10, true, 100, 1, 5, 1, 4, false);

INSERT INTO orders(id_order, fk_user, date, fk_chef, fk_code_payment, fk_method_payment, paid, confirmed, fk_image_payment, rated) values
    (1, 2, '2024-01-01 00:00:00', 4, 4, 1, true, true, 1, false),
    (2, 2, '2024-01-01 00:00:00', 4, 4, 1, true, true, 1, false);

INSERT INTO order_detail(id_order, id_dish, quantity) VALUES
    (1, 1, 1),
    (2, 2, 1);