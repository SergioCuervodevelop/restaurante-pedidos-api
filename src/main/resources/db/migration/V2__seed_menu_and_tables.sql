-- Datos iniciales para poder probar la API apenas arranca

INSERT INTO restaurant_tables (number, capacity, status) VALUES
    (1, 2, 'FREE'),
    (2, 4, 'FREE'),
    (3, 4, 'FREE'),
    (4, 6, 'FREE'),
    (5, 8, 'FREE');

INSERT INTO menu_items (name, category, price, available) VALUES
    ('Empanadas x3',        'STARTER',      9000.00,  TRUE),
    ('Patacones con hogao', 'STARTER',     12000.00,  TRUE),
    ('Bandeja paisa',       'MAIN_COURSE', 32000.00,  TRUE),
    ('Ajiaco santafereño',  'MAIN_COURSE', 28000.00,  TRUE),
    ('Mojarra frita',       'MAIN_COURSE', 35000.00,  TRUE),
    ('Arroz con leche',     'DESSERT',      8000.00,  TRUE),
    ('Postre de natas',     'DESSERT',      9500.00,  TRUE),
    ('Limonada de coco',    'DRINK',        9000.00,  TRUE),
    ('Jugo de lulo',        'DRINK',        7000.00,  TRUE),
    ('Gaseosa',             'DRINK',        5000.00,  TRUE);
