CREATE DATABASE IF NOT EXISTS activafit CHARACTER SET utf8mb4;
USE activafit;

CREATE TABLE tipo_membresia (
  id_tipo INT PRIMARY KEY,
  descripcion VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE socio (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  telefono VARCHAR(9) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE membresia (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_tipo INT NOT NULL,
  id_socio INT NOT NULL,
  codigo VARCHAR(8) NOT NULL UNIQUE,
  fecha_inicio DATE NOT NULL,
  duracion_meses INT NOT NULL CHECK (duracion_meses BETWEEN 1 AND 12),
  estado VARCHAR(12) NOT NULL CHECK (estado IN ('REGISTRADA','ACTIVA','FINALIZADA')),
  jornada VARCHAR(10) CHECK (jornada IN ('MANANA','TARDE','COMPLETA')),
  incluye_casillero INT CHECK (incluye_casillero IN (0,1)),
  clases_mensuales INT CHECK (clases_mensuales BETWEEN 1 AND 20),
  disciplina VARCHAR(12) CHECK (disciplina IN ('SPINNING','FUNCIONAL','PILATES')),
  sesiones_mensuales INT CHECK (sesiones_mensuales BETWEEN 1 AND 12),
  duracion_sesion INT CHECK (duracion_sesion IN (30,45,60)),
  FOREIGN KEY (id_tipo) REFERENCES tipo_membresia(id_tipo),
  FOREIGN KEY (id_socio) REFERENCES socio(id)
) ENGINE=InnoDB;

INSERT INTO tipo_membresia VALUES (1,'Libre'), (2,'Clases'), (3,'Personalizada');
INSERT INTO socio(id, nombre, telefono) VALUES
 (1,'Camila Rojas Fuentes','987412563'),
 (2,'Maturicio González Soto','956238741'),
 (3,'Valentin Muñoz Díaz','974105829');
INSERT INTO membresia(id_tipo,id_socio,codigo,fecha_inicio,duracion_meses,estado,jornada,incluye_casillero,clases_mensuales,disciplina,sesiones_mensuales,duracion_sesion) VALUES
 (1,1,'GYM-0001','2026-12-01',2,'REGISTRADA','TARDE',1,NULL,NULL,NULL,NULL),
 (2,1,'GYM-0002','2026-12-01',1,'REGISTRADA',NULL,NULL,8,'PILATES',NULL,NULL),
 (3,1,'GYM-0003','2026-12-01',1,'REGISTRADA',NULL,NULL,NULL,NULL,4,60);
