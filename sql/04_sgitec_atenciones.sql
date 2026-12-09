-- SGITEC WEB V3.0 | sgitec_atenciones
-- Ejecutar en una base vacía. No contiene datos personales ni credenciales.
-- Las referencias externas por ID se validan por API, sin FK entre bases.
BEGIN;
CREATE TABLE tipo_mantenimiento (
 id_tipo_mantenimiento BIGSERIAL PRIMARY KEY, codigo VARCHAR(40) NOT NULL UNIQUE, nombre VARCHAR(120) NOT NULL,
 descripcion VARCHAR(255), activo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE tipo_mantenimiento_empresa (
 id_empresa BIGINT NOT NULL, id_tipo_mantenimiento BIGINT NOT NULL REFERENCES tipo_mantenimiento(id_tipo_mantenimiento),
 habilitado BOOLEAN NOT NULL DEFAULT TRUE, PRIMARY KEY(id_empresa,id_tipo_mantenimiento)
);
CREATE TABLE asignacion (
 id_asignacion BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_detalle BIGINT NOT NULL, id_tecnico_afiliacion BIGINT NOT NULL,
 fecha_asignacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, fecha_fin TIMESTAMPTZ,
 estado VARCHAR(20) NOT NULL DEFAULT 'ASIGNADA' CHECK (estado IN ('ASIGNADA','EN_ATENCION','FINALIZADA','CANCELADA')),
 motivo TEXT, UNIQUE(id_empresa,id_asignacion)
);
CREATE UNIQUE INDEX uq_asignacion_vigente ON asignacion(id_empresa,id_detalle) WHERE estado IN ('ASIGNADA','EN_ATENCION');
CREATE TABLE atencion (
 id_atencion BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_asignacion BIGINT NOT NULL,
 id_tipo_mantenimiento BIGINT REFERENCES tipo_mantenimiento(id_tipo_mantenimiento),
 diagnostico TEXT, acciones TEXT, resultado TEXT, solucionado BOOLEAN NOT NULL DEFAULT FALSE,
 clave_solicitud VARCHAR(100), UNIQUE(id_empresa,id_asignacion,clave_solicitud),
 fecha_inicio TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, fecha_fin TIMESTAMPTZ,
 UNIQUE(id_empresa,id_atencion), FOREIGN KEY(id_empresa,id_asignacion) REFERENCES asignacion(id_empresa,id_asignacion),
 CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)
);
CREATE TABLE evidencia (
 id_evidencia BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_detalle BIGINT, id_atencion BIGINT, id_subido_por BIGINT NOT NULL,
 nombre_original VARCHAR(180) NOT NULL, clave_almacenamiento VARCHAR(500) NOT NULL UNIQUE,
 tipo_mime VARCHAR(60) NOT NULL CHECK (tipo_mime IN ('image/jpeg','image/png','application/pdf')),
 tamano_bytes BIGINT NOT NULL CHECK (tamano_bytes BETWEEN 1 AND 5242880), sha256 CHAR(64),
 fecha_subida TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, activo BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY(id_empresa,id_atencion) REFERENCES atencion(id_empresa,id_atencion)
);
CREATE INDEX ix_asignacion_tecnico ON asignacion(id_empresa,id_tecnico_afiliacion,estado);
CREATE INDEX ix_evidencia_ticket ON evidencia(id_empresa,id_incidencia);
CREATE TABLE auditoria (
 id_auditoria BIGSERIAL PRIMARY KEY,
 id_empresa BIGINT, id_actor BIGINT, operacion VARCHAR(80) NOT NULL,
 entidad VARCHAR(80) NOT NULL, id_referencia BIGINT,
 correlacion VARCHAR(64), fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 datos JSONB
);
CREATE INDEX ix_auditoria_empresa_fecha ON auditoria(id_empresa, fecha);
CREATE TABLE evento_pendiente (
 id_evento BIGSERIAL PRIMARY KEY, clave_evento VARCHAR(100) NOT NULL UNIQUE,
 id_empresa BIGINT, destino VARCHAR(80) NOT NULL, tipo VARCHAR(80) NOT NULL,
 contenido JSONB NOT NULL, estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','ENVIADO','ERROR')),
 intentos INT NOT NULL DEFAULT 0 CHECK (intentos >= 0), fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 proximo_intento TIMESTAMPTZ, ultimo_error TEXT
);
CREATE TABLE evento_recibido (
 clave_evento VARCHAR(100) PRIMARY KEY, fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO tipo_mantenimiento(codigo,nombre) VALUES ('CORRECTIVO','Correctivo'),('PREVENTIVO','Preventivo'),('DIAGNOSTICO','Diagnóstico');
COMMIT;
