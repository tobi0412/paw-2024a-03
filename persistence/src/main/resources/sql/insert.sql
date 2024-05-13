INSERT INTO order_status (code, status)
SELECT * FROM (VALUES
                   (1, 'Pendiente de confirmación'),
                   (2, 'Rechazado'),
                   (3, 'Pendiente de pago'),
                   (4, 'Pago realizado'),
                   (5, 'Listo para retirar')
              ) AS data(code, status)
WHERE (status) NOT IN (SELECT status FROM order_status);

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

INSERT INTO step (id_step, name)
SELECT name
FROM (VALUES
          (1, 'Entrada'), (2, 'Plato Principal'), (3, 'Postre')
     ) AS names (name)
WHERE NOT EXISTS (
    SELECT 1
    FROM step
    WHERE step.name = names.name
);
