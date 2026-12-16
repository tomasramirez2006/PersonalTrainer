-- Ejecutar una vez en phpMyAdmin. Se utiliza una base nueva para proteger la anterior.
CREATE DATABASE IF NOT EXISTS personaltrainer_db_final
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE personaltrainer_db_final;

CREATE TABLE planes_entrenamiento (
    id_plan INT AUTO_INCREMENT PRIMARY KEY,
    nombre_plan VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    valor_base_mensual INT NOT NULL CHECK (valor_base_mensual > 0)
) ENGINE=InnoDB;

CREATE TABLE clientes (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    edad INT NOT NULL CHECK (edad BETWEEN 10 AND 110),
    telefono VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE contratos (
    id_contrato INT AUTO_INCREMENT PRIMARY KEY,
    rut_cliente VARCHAR(12) NOT NULL,
    id_plan INT NOT NULL,
    sesiones_semanales INT NOT NULL CHECK (sesiones_semanales BETWEEN 1 AND 7),
    meses_duracion INT NOT NULL CHECK (meses_duracion BETWEEN 1 AND 24),
    monto_total INT NOT NULL CHECK (monto_total > 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
        CHECK (estado IN ('ACTIVO', 'PAUSADO', 'FINALIZADO')),
    CONSTRAINT fk_contrato_cliente FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_contrato_plan FOREIGN KEY (id_plan) REFERENCES planes_entrenamiento(id_plan)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO planes_entrenamiento (nombre_plan, descripcion, valor_base_mensual) VALUES
('Hipertrofia y Fuerza', 'Entrenamiento personalizado con cargas progresivas', 65000),
('Acondicionamiento Funcional', 'Mejora de resistencia cardiovascular y movilidad', 55000),
('Rehabilitacion y Movilidad', 'Sesiones de bajo impacto y fortalecimiento articular', 60000);

-- Datos ficticios para probar la aplicación.
INSERT INTO clientes (rut, nombre_completo, edad, telefono) VALUES
('18456321-5', 'Camila Rojas Soto', 29, '+56987654321'),
('6543210-2', 'Hernan Valdes Munoz', 67, '+56912345678');

-- Cliente regular: (65000 + 10000) * 3 = 225000.
-- Adulto mayor: 60000 * 0.80 * 2 = 96000.
INSERT INTO contratos (rut_cliente, id_plan, sesiones_semanales, meses_duracion, monto_total, estado) VALUES
('18456321-5', 1, 3, 3, 225000, 'ACTIVO'),
('6543210-2', 3, 2, 2, 96000, 'ACTIVO');
