-- Esquema inicial del microservicio de citas (PostgreSQL)

CREATE TABLE pacientes (
    id                BIGSERIAL PRIMARY KEY,
    tipo_documento    VARCHAR(2)   NOT NULL,
    numero_documento  VARCHAR(15)  NOT NULL,
    nombres           VARCHAR(80)  NOT NULL,
    apellidos         VARCHAR(80)  NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,
    telefono          VARCHAR(10)  NOT NULL,
    email             VARCHAR(120),
    CONSTRAINT uk_paciente_documento UNIQUE (tipo_documento, numero_documento),
    CONSTRAINT ck_paciente_tipo_doc CHECK (tipo_documento IN ('CC', 'TI', 'RC', 'CE', 'PA'))
);

CREATE TABLE medicos (
    id               BIGSERIAL PRIMARY KEY,
    registro_medico  VARCHAR(20)  NOT NULL UNIQUE,
    nombres          VARCHAR(80)  NOT NULL,
    apellidos        VARCHAR(80)  NOT NULL,
    especialidad     VARCHAR(30)  NOT NULL,
    activo           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE citas (
    id                  BIGSERIAL PRIMARY KEY,
    paciente_id         BIGINT       NOT NULL REFERENCES pacientes (id),
    medico_id           BIGINT       NOT NULL REFERENCES medicos (id),
    fecha_hora          TIMESTAMP    NOT NULL,
    motivo              VARCHAR(255) NOT NULL,
    estado              VARCHAR(15)  NOT NULL,
    motivo_cancelacion  VARCHAR(255),
    fecha_creacion      TIMESTAMP    NOT NULL,
    CONSTRAINT ck_cita_estado CHECK (estado IN ('PROGRAMADA', 'ATENDIDA', 'CANCELADA'))
);

CREATE INDEX idx_cita_medico_fecha ON citas (medico_id, fecha_hora);
CREATE INDEX idx_cita_paciente ON citas (paciente_id);

-- Garantía a nivel de base de datos: un médico no puede tener dos citas PROGRAMADAS en el mismo bloque,
-- aun si llegan dos peticiones simultáneas (índice único parcial de PostgreSQL).
CREATE UNIQUE INDEX uk_cita_medico_bloque_programada
    ON citas (medico_id, fecha_hora)
    WHERE estado = 'PROGRAMADA';
