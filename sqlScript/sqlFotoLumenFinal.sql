SELECT CURRENT_USER() AS usuario_autenticado, USER() AS usuario_sesion, VERSION() AS version_mysql, @@port AS puerto;

-- Crear base de datos para ir registrando las fotos reservadas
CREATE DATABASE IF NOT EXISTS reserva_fotos
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'alumno_java2'@'localhost'
IDENTIFIED BY 'duoc2026';

GRANT SELECT, INSERT, UPDATE, DELETE 
ON reserva_fotos.* 
TO 'alumno_java2'@'localhost';

SHOW GRANTS FOR 'alumno_java2'@'localhost';

-- Creación tabla Clientes
USE reserva_fotos;
SELECT CURRENT_USER(), DATABASE();

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(8) NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    correo VARCHAR(50) NOT NULL,

    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_codigo UNIQUE (codigo),
    CONSTRAINT ck_cliente_nombre
        CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_cliente_correo
        CHECK (correo REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$')
);

DESCRIBE cliente;
SHOW CREATE TABLE cliente;

ALTER TABLE cliente
MODIFY codigo VARCHAR(8) NULL;

-- Ver tabla cliente
SELECT * FROM cliente;

-- Ver tabla cliente ordenadas por código
SELECT codigo, nombre, correo
FROM cliente
ORDER BY codigo;

-- Creación tabla de reservas
CREATE TABLE IF NOT EXISTS reserva_foto (
	id_reserva INT AUTO_INCREMENT PRIMARY KEY,
	codigo VARCHAR(8) NOT NULL UNIQUE,
	id_cliente INT NOT NULL,

	tipo_reserva VARCHAR(20) NOT NULL,
	cantidad_sesiones INT NOT NULL,

	cantidad_personas INT NULL,
	fondo VARCHAR(20) NULL,

	escala VARCHAR(20) NULL,
	edicion VARCHAR(20) NULL,

	estado VARCHAR(30) NOT NULL,

	FOREIGN KEY(id_cliente)
		REFERENCES cliente(id_cliente),
		
	CONSTRAINT ck_tipo_reserva
		CHECK (tipo_reserva IN ('Retrato' , 'Producto')),
		
	CONSTRAINT ck_sesiones
		CHECK (cantidad_sesiones > 0),
        
	CONSTRAINT ck_personas
		CHECK (cantidad_personas IS NULL  OR cantidad_personas BETWEEN 1 and 500),
		
	CONSTRAINT ck_fondo
		CHECK (fondo IS NULL OR fondo IN ('Simple', 'Especial')),
		
	CONSTRAINT ck_escala
		CHECK (escala IS NULL OR escala IN ('Pequeña', 'Grande')),
		
	CONSTRAINT ck_edicion
		CHECK (edicion IS NULL OR edicion IN ('Básica', 'Avanzada'))
);


-- Se alterará la tabla de reservas para que según el tipo de reserva
-- solo posea sus atributos propios
ALTER TABLE reserva_foto
ADD CONSTRAINT ck_atributos_tipo
CHECK (
	(
		tipo_reserva = 'Retrato'
		AND cantidad_personas BETWEEN 1 AND 500
		AND fondo IN ('Simple' , 'Especial')
		AND escala IS NULL
		AND edicion IS NULL
	) OR (
    tipo_reserva = 'Producto'
    AND cantidad_personas IS NULL
    AND fondo IS NULL
    AND escala IN ('Pequeña', 'Grande')
    AND edicion IN ('Básica', 'Avanzada')
    )
);

-- Ver tabla reserva_foto
SELECT * FROM reserva_foto;

-- ver atributos de los elementos de reserva_foto
DESCRIBE reserva_foto;

