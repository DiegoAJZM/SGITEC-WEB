package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.HistorialEstado;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla historial_estado; no es una entidad JPA. */
public record HistorialEstadoEntity(
        Long idHistorial,
        Long idEmpresa,
        Long idIncidencia,
        Long idEstadoAnterior,
        Long idEstadoNuevo,
        Long idActor,
        String motivo,
        Instant fecha
) {
    public static HistorialEstadoEntity desdeFila(Map<String, Object> fila) {
        return new HistorialEstadoEntity(
                FilaJdbc.enteroLargo(fila, "id_historial"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_estado_anterior"),
                FilaJdbc.enteroLargo(fila, "id_estado_nuevo"),
                FilaJdbc.enteroLargo(fila, "id_actor"),
                FilaJdbc.texto(fila, "motivo"),
                FilaJdbc.instante(fila, "fecha"));
    }

    public HistorialEstado aModelo() {
        return new HistorialEstado(idHistorial, idEmpresa, idIncidencia, idEstadoAnterior, idEstadoNuevo, idActor, motivo, fecha);
    }
}
