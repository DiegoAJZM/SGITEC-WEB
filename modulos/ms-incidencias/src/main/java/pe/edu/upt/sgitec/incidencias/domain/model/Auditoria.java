package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de auditoria, independiente de JDBC y Spring. */
public record Auditoria(
        Long idAuditoria,
        Long idEmpresa,
        Long idActor,
        String operacion,
        String entidad,
        Long idReferencia,
        String correlacion,
        Instant fecha,
        String datos
) {}
