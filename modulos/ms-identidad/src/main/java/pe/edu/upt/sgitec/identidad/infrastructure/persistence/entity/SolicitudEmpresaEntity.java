package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.SolicitudEmpresa;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla solicitud_empresa; no es una entidad JPA. */
public record SolicitudEmpresaEntity(
        Long idSolicitud,
        Long idEmpresa,
        Long idSolicitante,
        Long idRevisor,
        String estado,
        String observacion,
        Instant fechaSolicitud,
        Instant fechaRevision
) {
    public static SolicitudEmpresaEntity desdeFila(Map<String, Object> fila) {
        return new SolicitudEmpresaEntity(
                FilaJdbc.enteroLargo(fila, "id_solicitud"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_solicitante"),
                FilaJdbc.enteroLargo(fila, "id_revisor"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.texto(fila, "observacion"),
                FilaJdbc.instante(fila, "fecha_solicitud"),
                FilaJdbc.instante(fila, "fecha_revision"));
    }

    public SolicitudEmpresa aModelo() {
        return new SolicitudEmpresa(idSolicitud, idEmpresa, idSolicitante, idRevisor, estado, observacion, fechaSolicitud, fechaRevision);
    }
}
