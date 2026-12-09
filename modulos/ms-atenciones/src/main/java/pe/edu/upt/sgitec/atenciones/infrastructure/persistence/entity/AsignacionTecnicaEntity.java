package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.atenciones.domain.model.AsignacionTecnica;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla asignacion; no es una entidad JPA. */
public record AsignacionTecnicaEntity(
        Long idAsignacion,
        Long idEmpresa,
        Long idIncidencia,
        Long idDetalle,
        Long idTecnicoAfiliacion,
        Instant fechaAsignacion,
        Instant fechaFin,
        String estado,
        String motivo
) {
    public static AsignacionTecnicaEntity desdeFila(Map<String, Object> fila) {
        return new AsignacionTecnicaEntity(
                FilaJdbc.enteroLargo(fila, "id_asignacion"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_detalle"),
                FilaJdbc.enteroLargo(fila, "id_tecnico_afiliacion"),
                FilaJdbc.instante(fila, "fecha_asignacion"),
                FilaJdbc.instante(fila, "fecha_fin"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.texto(fila, "motivo"));
    }

    public AsignacionTecnica aModelo() {
        return new AsignacionTecnica(idAsignacion, idEmpresa, idIncidencia, idDetalle, idTecnicoAfiliacion, fechaAsignacion, fechaFin, estado, motivo);
    }
}
