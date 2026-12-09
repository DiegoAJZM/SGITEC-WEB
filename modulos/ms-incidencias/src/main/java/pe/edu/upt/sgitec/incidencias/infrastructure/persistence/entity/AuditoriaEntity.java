package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.Auditoria;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla auditoria; no es una entidad JPA. */
public record AuditoriaEntity(
        Long idAuditoria,
        Long idEmpresa,
        Long idActor,
        String operacion,
        String entidad,
        Long idReferencia,
        String correlacion,
        Instant fecha,
        String datos
) {
    public static AuditoriaEntity desdeFila(Map<String, Object> fila) {
        return new AuditoriaEntity(
                FilaJdbc.enteroLargo(fila, "id_auditoria"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_actor"),
                FilaJdbc.texto(fila, "operacion"),
                FilaJdbc.texto(fila, "entidad"),
                FilaJdbc.enteroLargo(fila, "id_referencia"),
                FilaJdbc.texto(fila, "correlacion"),
                FilaJdbc.instante(fila, "fecha"),
                FilaJdbc.texto(fila, "datos"));
    }

    public Auditoria aModelo() {
        return new Auditoria(idAuditoria, idEmpresa, idActor, operacion, entidad, idReferencia, correlacion, fecha, datos);
    }
}
