-- SGITEC WEB V3.0 | sgitec_identidad
-- Ejecutar con psql en una base vacía. Los datos de ejemplo son opcionales.
-- Las referencias externas por ID se validan por API, sin FK entre bases.
BEGIN;
CREATE TABLE empresa (
 id_empresa BIGSERIAL PRIMARY KEY, ruc VARCHAR(11) NOT NULL UNIQUE,
 tipo_empresa VARCHAR(30) NOT NULL DEFAULT 'SIN_CLASIFICAR' CHECK (tipo_empresa IN ('EDUCACION','COMERCIO','INDUSTRIA','SERVICIOS','SALUD','TECNOLOGIA','SECTOR_PUBLICO','OTRO','SIN_CLASIFICAR')),
 razon_social VARCHAR(160) NOT NULL, correo VARCHAR(130) NOT NULL,
 estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','ACTIVA','RECHAZADA','SUSPENDIDA')),
 fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS empresa_apariencia (
 id_empresa BIGINT PRIMARY KEY REFERENCES empresa(id_empresa),
 color VARCHAR(7) NOT NULL DEFAULT '#1268c5' CHECK (color ~ '^#[0-9A-Fa-f]{6}$'),
 logo TEXT CHECK (logo IS NULL OR length(logo) <= 1500000),
 fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE usuario (
 id_usuario BIGSERIAL PRIMARY KEY, nombre VARCHAR(120) NOT NULL, apellido VARCHAR(80) NOT NULL,
 usuario VARCHAR(80) NOT NULL UNIQUE, correo VARCHAR(130) NOT NULL UNIQUE,
 clave_hash VARCHAR(255) NOT NULL, documento VARCHAR(25), activo BOOLEAN NOT NULL DEFAULT TRUE,
 fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE rol (
 id_rol BIGSERIAL PRIMARY KEY, codigo VARCHAR(40) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL,
 ambito VARCHAR(20) NOT NULL CHECK (ambito IN ('GLOBAL','EMPRESA'))
);
CREATE TABLE usuario_rol_global (
 id_usuario BIGINT NOT NULL REFERENCES usuario(id_usuario), id_rol BIGINT NOT NULL REFERENCES rol(id_rol),
 PRIMARY KEY(id_usuario,id_rol)
);
CREATE TABLE afiliacion (
 id_afiliacion BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL REFERENCES empresa(id_empresa),
 id_usuario BIGINT NOT NULL REFERENCES usuario(id_usuario), id_rol BIGINT NOT NULL REFERENCES rol(id_rol),
 estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','ACTIVA','SUSPENDIDA')),
 fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 UNIQUE(id_empresa,id_usuario), UNIQUE(id_empresa,id_afiliacion), UNIQUE(id_empresa,id_afiliacion,id_usuario)
);
CREATE TABLE solicitud_empresa (
 id_solicitud BIGSERIAL PRIMARY KEY, id_empresa BIGINT NOT NULL REFERENCES empresa(id_empresa),
 id_solicitante BIGINT NOT NULL REFERENCES usuario(id_usuario), id_revisor BIGINT REFERENCES usuario(id_usuario),
 estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','APROBADA','RECHAZADA')),
 observacion TEXT, fecha_solicitud TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, fecha_revision TIMESTAMPTZ,
 CHECK (estado <> 'RECHAZADA' OR observacion IS NOT NULL)
);
CREATE TABLE especialidad (
 id_especialidad BIGSERIAL PRIMARY KEY, codigo VARCHAR(40) NOT NULL UNIQUE, nombre VARCHAR(100) NOT NULL,
 activo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE perfil_tecnico (
 id_afiliacion BIGINT PRIMARY KEY REFERENCES afiliacion(id_afiliacion),
 disponible BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE tecnico_especialidad (
 id_afiliacion BIGINT NOT NULL REFERENCES perfil_tecnico(id_afiliacion),
 id_especialidad BIGINT NOT NULL REFERENCES especialidad(id_especialidad),
 PRIMARY KEY(id_afiliacion,id_especialidad)
);
CREATE TABLE sesion (
 id_sesion BIGSERIAL PRIMARY KEY, id_usuario BIGINT NOT NULL REFERENCES usuario(id_usuario),
 id_empresa BIGINT, id_afiliacion BIGINT, jti VARCHAR(100) NOT NULL UNIQUE,
 fecha_inicio TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, fecha_expiracion TIMESTAMPTZ NOT NULL,
 fecha_revocacion TIMESTAMPTZ, FOREIGN KEY(id_empresa,id_afiliacion,id_usuario) REFERENCES afiliacion(id_empresa,id_afiliacion,id_usuario),
 CHECK ((id_empresa IS NULL AND id_afiliacion IS NULL) OR (id_empresa IS NOT NULL AND id_afiliacion IS NOT NULL)),
 CHECK (fecha_expiracion > fecha_inicio)
);
CREATE TABLE notificacion (
 id_notificacion BIGSERIAL PRIMARY KEY, id_usuario BIGINT NOT NULL REFERENCES usuario(id_usuario),
 id_empresa BIGINT REFERENCES empresa(id_empresa), clave_evento VARCHAR(100) NOT NULL,
 titulo VARCHAR(160) NOT NULL, mensaje TEXT NOT NULL, referencia VARCHAR(100),
 fecha TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, leido BOOLEAN NOT NULL DEFAULT FALSE,
 fecha_lectura TIMESTAMPTZ, UNIQUE(id_usuario,clave_evento)
);
CREATE INDEX ix_afiliacion_empresa_estado ON afiliacion(id_empresa,estado);
CREATE INDEX ix_notificacion_usuario_fecha ON notificacion(id_usuario,fecha);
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
INSERT INTO rol(codigo,nombre,ambito) VALUES ('SUPER_ADMIN','Superadministrador','GLOBAL'),('ADMIN_EMPRESARIAL','Administrador empresarial','EMPRESA'),('EMPLEADO','Empleado','EMPRESA'),('TECNICO','Técnico interno','EMPRESA'),('SUPERVISOR','Supervisor','EMPRESA');
INSERT INTO especialidad(codigo,nombre) VALUES ('PERIFERICOS','Periféricos'),('SOFTWARE','Software'),('HARDWARE','Hardware'),('RED','Red'),('ENERGIA','Energía');

CREATE TABLE IF NOT EXISTS whatsapp_contacto (
    id_empresa bigint NOT NULL,
    id_usuario bigint NOT NULL,
    numero varchar(16) NOT NULL CHECK (numero ~ '^[1-9][0-9]{7,14}$'),
    autorizado boolean NOT NULL DEFAULT false,
    PRIMARY KEY (id_empresa,id_usuario)
);
CREATE TABLE IF NOT EXISTS whatsapp_envio (
    clave_evento varchar(100) PRIMARY KEY,
    id_empresa bigint NOT NULL,
    id_usuario bigint NOT NULL,
    id_incidencia bigint NOT NULL,
    estado_incidencia varchar(12) NOT NULL CHECK (estado_incidencia IN ('RESUELTA','CERRADA')),
    estado varchar(12) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE','ENVIANDO','ENVIADO','ERROR','OMITIDO')),
    fecha timestamptz NOT NULL DEFAULT now(),
    resultado varchar(100)
);
COMMIT;

-- Datos de ejemplo (CARGAR_DEMO en Docker).
\if :{?cargar_demo}
\else
\set cargar_demo true
\endif
\if :cargar_demo
BEGIN;
INSERT INTO empresa (id_empresa, ruc, razon_social, correo, estado) VALUES
('1', '20900000001', 'Empresa-Grupo1', 'grupo1@sgilti.test', 'ACTIVA'),
('2', '20900000002', 'Empresa-Grupo2', 'grupo2@sgilti.test', 'ACTIVA'),
('3', '20900000003', 'Empresa-Grupo3', 'grupo3@sgilti.test', 'ACTIVA'),
('4', '20900000004', 'Empresa-Grupo4', 'grupo4@sgilti.test', 'ACTIVA'),
('5', '20900000005', 'Empresa-Grupo5', 'grupo5@sgilti.test', 'ACTIVA'),
('6', '20900000006', 'Empresa-Grupo6', 'grupo6@sgilti.test', 'ACTIVA');
INSERT INTO usuario (id_usuario, nombre, apellido, usuario, correo, documento, clave_hash, activo) VALUES
('1', 'Super', 'Administrador', 'admin@sgilti.com', 'admin@sgilti.com', NULL, '$2y$10$VbpK2PRHBOu5D4nisl.3gOB5wD7qsuDSrh0IgI8B9JrmFN2dY6xCa', 'true'),
('2', 'Administrador', 'Grupo1', 'grupo1.admin', 'grupo1.admin@sgilti.test', NULL, '$2y$12$8aDeXI3aPB6KyE4xzl6gU.c6TP7LoBuKjbRqF1FEX2bluRNRt8qce', 'true'),
('3', 'Empleado', 'Grupo1-1', 'grupo1.docente.1', 'grupo1.docente.1@sgilti.test', NULL, '$2y$12$4yGodzkGkSAVPpjR5QKo3ODISptga/1q487TW/xo2qUAX0KxzGv.6', 'true'),
('4', 'Empleado', 'Grupo1-2', 'grupo1.docente.2', 'grupo1.docente.2@sgilti.test', NULL, '$2y$12$rbP/.aUgbHVQoQXqe8xDdOEfysAhj1VtgWtXTXg39rGIRjWkXr29i', 'true'),
('5', 'Empleado', 'Grupo1-3', 'grupo1.docente.3', 'grupo1.docente.3@sgilti.test', NULL, '$2y$12$PfBiKIsCjxfHXlekmCrknu7JTdCl8emil6ycXaF/s4r4Mhk0Q4nwW', 'true'),
('6', 'Empleado', 'Grupo1-4', 'grupo1.docente.4', 'grupo1.docente.4@sgilti.test', NULL, '$2y$12$Xj28PDTXQCu7VwzKqdRIouFHnT.tzAi5oz2Rvyuqb3jE2AmNd6m/m', 'true'),
('7', 'Empleado', 'Grupo1-5', 'grupo1.docente.5', 'grupo1.docente.5@sgilti.test', NULL, '$2y$12$Z0.K4l4DJaw.s33oIqj/aeqvmcZ.A41hGNQFYVNvXMxBOJ3G0zpKa', 'true'),
('8', 'Tecnico', 'Grupo1-1', 'grupo1.tecnico.1', 'grupo1.tecnico.1@sgilti.test', NULL, '$2y$12$daofQDX/ktgmnOF/AyV1huCfwxYCgft2UQggDTLHnvhTEnXRpsFue', 'true'),
('9', 'Tecnico', 'Grupo1-2', 'grupo1.tecnico.2', 'grupo1.tecnico.2@sgilti.test', NULL, '$2y$12$ljLsV27bRgF3aEOeogJWJO0TXTIVMKjajv3kxU4wagcjIy8qLqPyS', 'true'),
('10', 'Tecnico', 'Grupo1-3', 'grupo1.tecnico.3', 'grupo1.tecnico.3@sgilti.test', NULL, '$2y$12$pEPULq1vHGfS63ddQrZ13u9O/C4KiOygWxEH0NtRryGLR1syifxFG', 'true'),
('11', 'Supervisor', 'Grupo1', 'grupo1.supervisor.1', 'grupo1.supervisor.1@sgilti.test', NULL, '$2y$12$.ODl81ogaaVm7N8c/NhEgOCMcUGxPo41jesU62VZoQlrhG8vQvtf.', 'true'),
('12', 'Administrador', 'Grupo2', 'grupo2.admin', 'grupo2.admin@sgilti.test', NULL, '$2y$12$JG56hu2EWsIUsm/zybeIGe8BuVNtHM9dgqXeYwtllDzi9E1J3Hzea', 'true'),
('13', 'Empleado', 'Grupo2-1', 'grupo2.docente.1', 'grupo2.docente.1@sgilti.test', NULL, '$2y$12$WhBO5SpNlVwmvpS3rYNCGOSHUmBpGqB10jmMEWJixHoMOqhKLrVUu', 'true'),
('14', 'Empleado', 'Grupo2-2', 'grupo2.docente.2', 'grupo2.docente.2@sgilti.test', NULL, '$2y$12$hHaqsPdGj5cz65Yu1NyLeu1G6KVBxHG7/S5f6ya3QGavMpoUqJWSq', 'true'),
('15', 'Empleado', 'Grupo2-3', 'grupo2.docente.3', 'grupo2.docente.3@sgilti.test', NULL, '$2y$12$O/sT0nm1BzOqm./KOiziVunfufjrpdHNYM1N2Z2M1Ewi7YznTRjuS', 'true'),
('16', 'Empleado', 'Grupo2-4', 'grupo2.docente.4', 'grupo2.docente.4@sgilti.test', NULL, '$2y$12$5mUqj2IdQtIzp4lcCvy7ZOEcG7fAgOwMHaQc6KvZD5HKOxBPhz6Cq', 'true'),
('17', 'Empleado', 'Grupo2-5', 'grupo2.docente.5', 'grupo2.docente.5@sgilti.test', NULL, '$2y$12$ZSaBUSMwLvYOTHy7D0sF4uX9V0eesXnP8xJa.Fvd6/ttJ7psi6XrW', 'true'),
('18', 'Tecnico', 'Grupo2-1', 'grupo2.tecnico.1', 'grupo2.tecnico.1@sgilti.test', NULL, '$2y$12$3Llr3dIv3OsEx1X5WxHgfeQVkvg7RxkBqVnsOhaax.B3.Nwe2KoR2', 'true'),
('19', 'Tecnico', 'Grupo2-2', 'grupo2.tecnico.2', 'grupo2.tecnico.2@sgilti.test', NULL, '$2y$12$/7LGxDRptRl3LkvGWfBu5u5jsWoMwxaWur6XVCW3boZizY65KemhC', 'true'),
('20', 'Tecnico', 'Grupo2-3', 'grupo2.tecnico.3', 'grupo2.tecnico.3@sgilti.test', NULL, '$2y$12$oCR/.3BN2Oxdbgw4j3hFXeWBcH7AZYIQxU5aU7YyHvOGZG8ln2TKK', 'true'),
('21', 'Supervisor', 'Grupo2', 'grupo2.supervisor.1', 'grupo2.supervisor.1@sgilti.test', NULL, '$2y$12$KBRjHvSFmmxCSdFmPA1BkecVBYU/o0Ip8nzyz57pu2W9AkHrATrpK', 'true'),
('22', 'Administrador', 'Grupo3', 'grupo3.admin', 'grupo3.admin@sgilti.test', NULL, '$2y$12$ubZADhm4xzhph35kmk0VVeyg5pHY.MKCo6m5UkT1tTIRq.pvOJ5IK', 'true'),
('23', 'Empleado', 'Grupo3-1', 'grupo3.docente.1', 'grupo3.docente.1@sgilti.test', NULL, '$2y$12$5q2U.wgaVHerj3JkkE4n9eAnZGNTPTfHHJgUegk6.8ymNdbbC3Mqi', 'true'),
('24', 'Empleado', 'Grupo3-2', 'grupo3.docente.2', 'grupo3.docente.2@sgilti.test', NULL, '$2y$12$Jxnoe59.32HoEHKW4/E.4OQIYFeHai4bmWoOUV8XluaZhvSMYvUk2', 'true'),
('25', 'Empleado', 'Grupo3-3', 'grupo3.docente.3', 'grupo3.docente.3@sgilti.test', NULL, '$2y$12$wp1SUp8MklMn1MbSzE5bxOcB1DJHwU84u..TYwyW9KGDHSxx3n8YS', 'true'),
('26', 'Empleado', 'Grupo3-4', 'grupo3.docente.4', 'grupo3.docente.4@sgilti.test', NULL, '$2y$12$GJxhT7DpB./Nxehp6uKx6e6AnYdvARjqUFcdUM.0Q7JHDuA3.n1Nq', 'true'),
('27', 'Empleado', 'Grupo3-5', 'grupo3.docente.5', 'grupo3.docente.5@sgilti.test', NULL, '$2y$12$smf6Qxyy.S010rtoZvAtOuBX9dUhk1bhtSkdseuLqfs.XtBfjB3BO', 'true'),
('28', 'Tecnico', 'Grupo3-1', 'grupo3.tecnico.1', 'grupo3.tecnico.1@sgilti.test', NULL, '$2y$12$R1obCmrGTl6MfE3KtPSxAulk1JxMxj5yO9hedx.fd/kNo4IOE65hi', 'true'),
('29', 'Tecnico', 'Grupo3-2', 'grupo3.tecnico.2', 'grupo3.tecnico.2@sgilti.test', NULL, '$2y$12$YCuss6arzIm3qHW4ckMSW.Tv/szh.S7erjaygSeZZV01QNJ5brd.u', 'true'),
('30', 'Tecnico', 'Grupo3-3', 'grupo3.tecnico.3', 'grupo3.tecnico.3@sgilti.test', NULL, '$2y$12$FfAdFT8UWxeH9cCJxH7jZOM5v2vnmZytIr3CDNHtbv0Ih8r3byGtG', 'true'),
('31', 'Supervisor', 'Grupo3', 'grupo3.supervisor.1', 'grupo3.supervisor.1@sgilti.test', NULL, '$2y$12$a2IFB4Q1PSaN6EPFkgnGZ.IE8Rx5sQvQY4aEltiVGPczP3oRXyCyS', 'true'),
('32', 'Administrador', 'Grupo4', 'grupo4.admin', 'grupo4.admin@sgilti.test', NULL, '$2y$12$Hzwj1NYX8ZgttySMls2aV.dfk8I0l4RKymXwZ2IYgsRpeHkUGFaAu', 'true'),
('33', 'Empleado', 'Grupo4-1', 'grupo4.docente.1', 'grupo4.docente.1@sgilti.test', NULL, '$2y$12$kWy1B1bK4xuCAfq1AVdMDOq0tv2/JaXhu5SCoqf49plLjYzorGUq2', 'true'),
('34', 'Empleado', 'Grupo4-2', 'grupo4.docente.2', 'grupo4.docente.2@sgilti.test', NULL, '$2y$12$5awPRIl1MKa9v6bwPihiQOl.gl3TXJsHEqoPpMQTqUEB6MZKct4XC', 'true'),
('35', 'Empleado', 'Grupo4-3', 'grupo4.docente.3', 'grupo4.docente.3@sgilti.test', NULL, '$2y$12$jQGMV09PWT6QncK8Dv5ENOynP6sl/9UI46lQI8FjVJ5/Pn7i3NVee', 'true'),
('36', 'Empleado', 'Grupo4-4', 'grupo4.docente.4', 'grupo4.docente.4@sgilti.test', NULL, '$2y$12$PTECiytMkzF0BHVlJvvbK.TrGu.4YMNCHCuTk8Hq.zDIqLyKtwqrK', 'true'),
('37', 'Empleado', 'Grupo4-5', 'grupo4.docente.5', 'grupo4.docente.5@sgilti.test', NULL, '$2y$12$CKLr931DASZM3P4cClDIRObFisY80K/DAWvllhVHwhF/96/zugdqK', 'true'),
('38', 'Tecnico', 'Grupo4-1', 'grupo4.tecnico.1', 'grupo4.tecnico.1@sgilti.test', NULL, '$2y$12$kI0UimrgYj64W1kZRIXHJOp/ITH2jO6s6k.hDMxWswMnQI7U1evnW', 'true'),
('39', 'Tecnico', 'Grupo4-2', 'grupo4.tecnico.2', 'grupo4.tecnico.2@sgilti.test', NULL, '$2y$12$7rJZ94MZiA6sbx.wXtTS2u6uKyn.KtcRpHqT1hYnUP0p9v2ZMthZC', 'true'),
('40', 'Tecnico', 'Grupo4-3', 'grupo4.tecnico.3', 'grupo4.tecnico.3@sgilti.test', NULL, '$2y$12$KmhBAcd6MH35UxCjYytzc.vKhFEpUq3voc9TmHr6HoiZOQp7wkKT.', 'true'),
('41', 'Supervisor', 'Grupo4', 'grupo4.supervisor.1', 'grupo4.supervisor.1@sgilti.test', NULL, '$2y$12$SVvzrQyRjbgElKHMyUbcou6nOHHWrKNsPh3Fdj.6LvGKGdN1EZwb6', 'true'),
('42', 'Administrador', 'Grupo5', 'grupo5.admin', 'grupo5.admin@sgilti.test', NULL, '$2y$12$6.jpYAZdxhPsxByKjbIOq.u1Y0sXpsTLBklcoSgc/KVcyOee8UapW', 'true'),
('43', 'Empleado', 'Grupo5-1', 'grupo5.docente.1', 'grupo5.docente.1@sgilti.test', NULL, '$2y$12$5zFxEpBU1z7jqklqzS.F/uyS5jB8RF4nvwAjlCqbdZnA2DZZpVB7e', 'true'),
('44', 'Empleado', 'Grupo5-2', 'grupo5.docente.2', 'grupo5.docente.2@sgilti.test', NULL, '$2y$12$nkq9LdBW7Z3qOXOBoXr/tuW6w0pqj5pIHoqMI1NWeXD4.Vw.osLqa', 'true'),
('45', 'Empleado', 'Grupo5-3', 'grupo5.docente.3', 'grupo5.docente.3@sgilti.test', NULL, '$2y$12$6/sF6e00W3YcN.irRm5XKOhaGb7dlU8rKMHKjIbzDd.ocz6hGwG7K', 'true'),
('46', 'Empleado', 'Grupo5-4', 'grupo5.docente.4', 'grupo5.docente.4@sgilti.test', NULL, '$2y$12$dl2pKfHygCPUiLQSa277ae35C.y6IQhb9RyKfnOvOLeC7XPpPmEHy', 'true'),
('47', 'Empleado', 'Grupo5-5', 'grupo5.docente.5', 'grupo5.docente.5@sgilti.test', NULL, '$2y$12$7Di1XMBqdB1P9y/JT1bKyOffzxzrqqiYoRsgjahsl.Bizfi2.eKXS', 'true'),
('48', 'Tecnico', 'Grupo5-1', 'grupo5.tecnico.1', 'grupo5.tecnico.1@sgilti.test', NULL, '$2y$12$e2sA32jWOsjCk9rXlEc7q.hlQ8TQLt9XAmtfA55uoEsbxd3rynT/G', 'true'),
('49', 'Tecnico', 'Grupo5-2', 'grupo5.tecnico.2', 'grupo5.tecnico.2@sgilti.test', NULL, '$2y$12$nrMBm6Ht9zGWWVOZR9kjB.BenKLweTW.D4rmL14As59lOg98niDzK', 'true'),
('50', 'Tecnico', 'Grupo5-3', 'grupo5.tecnico.3', 'grupo5.tecnico.3@sgilti.test', NULL, '$2y$12$shNdxgK6d.y9qgxA0plUIOsFYzUVPQrt49TovalaM/xSnnNp..HGy', 'true'),
('51', 'Supervisor', 'Grupo5', 'grupo5.supervisor.1', 'grupo5.supervisor.1@sgilti.test', NULL, '$2y$12$R21Zyp.7TTazfThCUdNGOuAjStFUxvKKcKgbZAy/2My30wcC7il4i', 'true'),
('52', 'Administrador', 'Grupo6', 'grupo6.admin', 'grupo6.admin@sgilti.test', NULL, '$2y$12$SwT0cP8OKyanLY0oKttGZ.GczFjTaBuVCZ9QH65TBLXNRfNYWUhrq', 'true'),
('53', 'Empleado', 'Grupo6-1', 'grupo6.docente.1', 'grupo6.docente.1@sgilti.test', NULL, '$2y$12$XrmxI/I/BIqodx0w7Dl.T.84vufX4JqqdYE7rUtJztWqeqOyAMXga', 'true'),
('54', 'Empleado', 'Grupo6-2', 'grupo6.docente.2', 'grupo6.docente.2@sgilti.test', NULL, '$2y$12$BrO1/pcrFv6uCopbDZ.RfOJ./LNTpMzE9DPn2gmZP2kSkuE4LOeam', 'true'),
('55', 'Empleado', 'Grupo6-3', 'grupo6.docente.3', 'grupo6.docente.3@sgilti.test', NULL, '$2y$12$/SMLhgUiL223iYvvT/xASeyb3sJgaEmL3OsmRDVIsh8Q/zQPc0iAm', 'true'),
('56', 'Empleado', 'Grupo6-4', 'grupo6.docente.4', 'grupo6.docente.4@sgilti.test', NULL, '$2y$12$js8bHfc.z22ZC61oW0bYuuv9CaCUUw.K8Gs03QjVcL0JwVyHAcHNm', 'true'),
('57', 'Empleado', 'Grupo6-5', 'grupo6.docente.5', 'grupo6.docente.5@sgilti.test', NULL, '$2y$12$RpZfFrHomDFeETMhP6M44u33rBp.GdAHBE8Yl52LEZtNQsImzISxi', 'true'),
('58', 'Tecnico', 'Grupo6-1', 'grupo6.tecnico.1', 'grupo6.tecnico.1@sgilti.test', NULL, '$2y$12$iGHIXKBu9LkTVG1kQ5tItucdI2MPA0Uno/WDe5BY9xp9WqS5xhwKq', 'true'),
('59', 'Tecnico', 'Grupo6-2', 'grupo6.tecnico.2', 'grupo6.tecnico.2@sgilti.test', NULL, '$2y$12$8N9Vd8a2.AL8Dlxh3YIhd.yZ69jzzIUUI/882dWmcf.tZ7p8EvEuW', 'true'),
('60', 'Tecnico', 'Grupo6-3', 'grupo6.tecnico.3', 'grupo6.tecnico.3@sgilti.test', NULL, '$2y$12$Zhuh3qGSVfYiVjp/ndLQVegDCc0Z/ju2uIJ6tZXUgX9BYufpftMhu', 'true'),
('61', 'Supervisor', 'Grupo6', 'grupo6.supervisor.1', 'grupo6.supervisor.1@sgilti.test', NULL, '$2y$12$BFmq1mWOcZwWy9hPWvIx0uW90dv5BUq1c1gmKAQw/1wlJB0k4dJFS', 'true');
INSERT INTO afiliacion (id_afiliacion, id_usuario, id_empresa, id_rol, estado) VALUES
('1', '2', '1', '2', 'ACTIVA'),
('2', '3', '1', '3', 'ACTIVA'),
('3', '4', '1', '3', 'ACTIVA'),
('4', '5', '1', '3', 'ACTIVA'),
('5', '6', '1', '3', 'ACTIVA'),
('6', '7', '1', '3', 'ACTIVA'),
('7', '8', '1', '4', 'ACTIVA'),
('8', '9', '1', '4', 'ACTIVA'),
('9', '10', '1', '4', 'ACTIVA'),
('10', '11', '1', '5', 'ACTIVA'),
('11', '12', '2', '2', 'ACTIVA'),
('12', '13', '2', '3', 'ACTIVA'),
('13', '14', '2', '3', 'ACTIVA'),
('14', '15', '2', '3', 'ACTIVA'),
('15', '16', '2', '3', 'ACTIVA'),
('16', '17', '2', '3', 'ACTIVA'),
('17', '18', '2', '4', 'ACTIVA'),
('18', '19', '2', '4', 'ACTIVA'),
('19', '20', '2', '4', 'ACTIVA'),
('20', '21', '2', '5', 'ACTIVA'),
('21', '22', '3', '2', 'ACTIVA'),
('22', '23', '3', '3', 'ACTIVA'),
('23', '24', '3', '3', 'ACTIVA'),
('24', '25', '3', '3', 'ACTIVA'),
('25', '26', '3', '3', 'ACTIVA'),
('26', '27', '3', '3', 'ACTIVA'),
('27', '28', '3', '4', 'ACTIVA'),
('28', '29', '3', '4', 'ACTIVA'),
('29', '30', '3', '4', 'ACTIVA'),
('30', '31', '3', '5', 'ACTIVA'),
('31', '32', '4', '2', 'ACTIVA'),
('32', '33', '4', '3', 'ACTIVA'),
('33', '34', '4', '3', 'ACTIVA'),
('34', '35', '4', '3', 'ACTIVA'),
('35', '36', '4', '3', 'ACTIVA'),
('36', '37', '4', '3', 'ACTIVA'),
('37', '38', '4', '4', 'ACTIVA'),
('38', '39', '4', '4', 'ACTIVA'),
('39', '40', '4', '4', 'ACTIVA'),
('40', '41', '4', '5', 'ACTIVA'),
('41', '42', '5', '2', 'ACTIVA'),
('42', '43', '5', '3', 'ACTIVA'),
('43', '44', '5', '3', 'ACTIVA'),
('44', '45', '5', '3', 'ACTIVA'),
('45', '46', '5', '3', 'ACTIVA'),
('46', '47', '5', '3', 'ACTIVA'),
('47', '48', '5', '4', 'ACTIVA'),
('48', '49', '5', '4', 'ACTIVA'),
('49', '50', '5', '4', 'ACTIVA'),
('50', '51', '5', '5', 'ACTIVA'),
('51', '52', '6', '2', 'ACTIVA'),
('52', '53', '6', '3', 'ACTIVA'),
('53', '54', '6', '3', 'ACTIVA'),
('54', '55', '6', '3', 'ACTIVA'),
('55', '56', '6', '3', 'ACTIVA'),
('56', '57', '6', '3', 'ACTIVA'),
('57', '58', '6', '4', 'ACTIVA'),
('58', '59', '6', '4', 'ACTIVA'),
('59', '60', '6', '4', 'ACTIVA'),
('60', '61', '6', '5', 'ACTIVA');
INSERT INTO usuario_rol_global(id_usuario,id_rol) VALUES (1,1);
INSERT INTO perfil_tecnico(id_afiliacion) SELECT id_afiliacion FROM afiliacion WHERE id_rol=4;
INSERT INTO tecnico_especialidad SELECT p.id_afiliacion,e.id_especialidad FROM perfil_tecnico p CROSS JOIN especialidad e;
INSERT INTO solicitud_empresa(id_empresa,id_solicitante,id_revisor,estado,fecha_revision) SELECT id_empresa,id_usuario,1,'APROBADA',now() FROM afiliacion WHERE id_rol=2;
SELECT setval(pg_get_serial_sequence('empresa','id_empresa'),(SELECT max(id_empresa) FROM empresa));
SELECT setval(pg_get_serial_sequence('usuario','id_usuario'),(SELECT max(id_usuario) FROM usuario));
SELECT setval(pg_get_serial_sequence('afiliacion','id_afiliacion'),(SELECT max(id_afiliacion) FROM afiliacion));
COMMIT;
\endif
