-- SGITEC WEB V3.0 | sgitec_incidencias
-- Ejecutar en una base vacía. No contiene datos personales ni credenciales.
-- Las referencias externas por ID se validan por API, sin FK entre bases.
BEGIN;
CREATE TABLE tipo_incidencia (
 id_tipo BIGSERIAL PRIMARY KEY, codigo VARCHAR(40) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL
);
CREATE TABLE prioridad (
 id_prioridad BIGSERIAL PRIMARY KEY, codigo VARCHAR(20) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL,
 nivel INT NOT NULL UNIQUE CHECK (nivel > 0), horas_base INT NOT NULL CHECK (horas_base > 0)
);
CREATE TABLE estado_incidencia (
 id_estado BIGSERIAL PRIMARY KEY, codigo VARCHAR(30) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL
);
CREATE TABLE politica_sla (
 id_politica BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_prioridad BIGINT NOT NULL REFERENCES prioridad(id_prioridad),
 horas_resolucion INT NOT NULL CHECK (horas_resolucion > 0), UNIQUE(id_empresa,id_prioridad)
);
CREATE TABLE incidencia (
 id_incidencia BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_ubicacion BIGINT NOT NULL,
 id_reportante BIGINT NOT NULL, id_tipo BIGINT NOT NULL REFERENCES tipo_incidencia(id_tipo),
 id_prioridad BIGINT NOT NULL REFERENCES prioridad(id_prioridad), id_estado BIGINT NOT NULL REFERENCES estado_incidencia(id_estado),
 id_incidencia_origen BIGINT, clave_solicitud VARCHAR(100) NOT NULL,
 descripcion TEXT NOT NULL, analisis_ia JSONB CHECK (analisis_ia IS NULL OR jsonb_typeof(analisis_ia) = 'object'), categoria_sugerida VARCHAR(40),
 horas_sla INT NOT NULL CHECK (horas_sla > 0), fecha_registro TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 fecha_vencimiento TIMESTAMPTZ NOT NULL, fecha_resolucion TIMESTAMPTZ, fecha_cierre TIMESTAMPTZ,
 fecha_aviso_sla TIMESTAMPTZ, motivo_cancelacion TEXT, justificacion_cierre TEXT,
 UNIQUE(id_empresa,id_incidencia), UNIQUE(id_empresa,clave_solicitud),
 FOREIGN KEY(id_empresa,id_incidencia_origen) REFERENCES incidencia(id_empresa,id_incidencia),
 CHECK (fecha_vencimiento > fecha_registro)
);
CREATE TABLE detalle_incidencia (
 id_detalle BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_activo BIGINT NOT NULL, activo BOOLEAN NOT NULL DEFAULT TRUE,
 estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','ASIGNADA','EN_ATENCION','RESUELTA','CANCELADA')),
 fecha_resolucion TIMESTAMPTZ, UNIQUE(id_incidencia,id_activo), UNIQUE(id_empresa,id_detalle), UNIQUE(id_empresa,id_incidencia,id_detalle),
 FOREIGN KEY(id_empresa,id_incidencia) REFERENCES incidencia(id_empresa,id_incidencia)
);
CREATE TABLE historial_estado (
 id_historial BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_estado_anterior BIGINT REFERENCES estado_incidencia(id_estado), id_estado_nuevo BIGINT NOT NULL REFERENCES estado_incidencia(id_estado),
 id_actor BIGINT, motivo TEXT, fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(id_empresa,id_incidencia) REFERENCES incidencia(id_empresa,id_incidencia)
);
CREATE TABLE conformidad (
 id_conformidad BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_reportante BIGINT NOT NULL, conforme BOOLEAN NOT NULL, motivo TEXT,
 fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(id_empresa,id_incidencia) REFERENCES incidencia(id_empresa,id_incidencia),
 UNIQUE(id_empresa,id_incidencia,id_conformidad),
 CHECK (conforme = TRUE OR motivo IS NOT NULL)
);
CREATE TABLE conformidad_detalle (
 id_empresa BIGINT NOT NULL, id_incidencia BIGINT NOT NULL,
 id_conformidad BIGINT NOT NULL, id_detalle BIGINT NOT NULL, PRIMARY KEY(id_conformidad,id_detalle),
 FOREIGN KEY(id_empresa,id_incidencia,id_conformidad) REFERENCES conformidad(id_empresa,id_incidencia,id_conformidad),
 FOREIGN KEY(id_empresa,id_incidencia,id_detalle) REFERENCES detalle_incidencia(id_empresa,id_incidencia,id_detalle)
);
CREATE INDEX ix_incidencia_empresa_estado ON incidencia(id_empresa,id_estado,fecha_registro);
CREATE INDEX ix_incidencia_sla ON incidencia(id_estado,fecha_vencimiento);
CREATE INDEX ix_detalle_activo ON detalle_incidencia(id_empresa,id_activo);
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
INSERT INTO tipo_incidencia(codigo,nombre) VALUES ('PERIFERICOS','Periféricos'),('SOFTWARE','Software'),('HARDWARE','Hardware'),('RED','Red'),('ENERGIA','Energía');
INSERT INTO prioridad(codigo,nombre,nivel,horas_base) VALUES ('BAJA','Baja',1,72),('MEDIA','Media',2,24),('ALTA','Alta',3,8),('CRITICA','Crítica',4,4);
INSERT INTO estado_incidencia(codigo,nombre) VALUES ('REPORTADA','Reportada'),('ASIGNADA','Asignada'),('EN_ATENCION','En atención'),('RESUELTA','Resuelta'),('CERRADA','Cerrada'),('CANCELADA','Cancelada');
COMMIT;
