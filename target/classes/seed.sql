-- Datos de prueba para la demo del casino

INSERT INTO estudiante (rut, qr_token, nombre, apellido, curso, saldo_general, saldo_almuerzos) VALUES
  ('20.111.222-3', 'QR-GT-0001', 'Sofía',    'Rojas Vera',     '7° Básico A', 12500, 5),
  ('20.222.333-4', 'QR-GT-0002', 'Matías',   'Pizarro Lagos',  '8° Básico B',  8000, 3),
  ('20.333.444-5', 'QR-GT-0003', 'Antonia',  'Salazar Ruiz',   '1° Medio A',  15000, 0),
  ('20.444.555-6', 'QR-GT-0004', 'Diego',    'Muñoz Espinoza', '2° Medio A',   3500, 10),
  ('20.555.666-7', 'QR-GT-0005', 'Catalina', 'Pérez Torres',   '6° Básico C',  6000, 2);

INSERT INTO producto (codigo, nombre, categoria, precio, stock) VALUES
  ('ALM-001', 'Almuerzo del día',          'ALMUERZO', 3500,  50),
  ('ALM-002', 'Almuerzo vegetariano',      'ALMUERZO', 3700,  30),
  ('COL-001', 'Sándwich pollo palta',      'COLACION', 1800,  40),
  ('COL-002', 'Sándwich queso',            'COLACION', 1200,  40),
  ('COL-003', 'Empanada de pino',          'COLACION', 1500,  35),
  ('COL-004', 'Ensalada de frutas',        'COLACION', 1400,  25),
  ('BEB-001', 'Agua mineral 500ml',        'BEBIDA',    800, 100),
  ('BEB-002', 'Jugo natural durazno',      'BEBIDA',   1200,  60),
  ('BEB-003', 'Leche con plátano',         'BEBIDA',   1100,  40),
  ('GOL-001', 'Galletas de avena',         'GOLOSINA',  700,  80),
  ('GOL-002', 'Barra de cereal',           'GOLOSINA',  900,  60),
  ('GOL-003', 'Chocolate',                 'GOLOSINA', 1000,  50);
