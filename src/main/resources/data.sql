INSERT INTO afiliado (id, documento, estado_poliza, inicio_poliza)
VALUES
('AF-01', '1001001001', 'ACTIVA', '2025-01-01'),
('AF-02', '1001001002', 'ACTIVA', '2025-06-01'),
('AF-03', '1001001003', 'SUSPENDIDA', '2024-01-01'),
('AF-04', '1001001004', 'ACTIVA', '2026-01-01'),
('AF-05', '1001001005', 'ACTIVA', '2025-03-15');

INSERT INTO servicio (codigo, nombre, carencia_dias, cupo_anual)
VALUES
('CONS-ESP', 'Consulta especializada', 30, 10),
('RM-ROD', 'Resonancia magnética de rodilla', 90, 2),
('TER-FIS', 'Terapia física', 15, 20),
('CIR-AMB', 'Cirugía ambulatoria', 180, 1);