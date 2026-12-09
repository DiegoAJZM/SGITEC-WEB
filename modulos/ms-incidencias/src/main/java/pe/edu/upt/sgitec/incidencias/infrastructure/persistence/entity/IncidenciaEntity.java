package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.Incidencia;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla incidencia; no es una entidad JPA. */
public record IncidenciaEntity(
        Long idIncidencia,
        Long idEmpresa,
        Long idUbicacion,
        Long idReportante,
        Long idTipo,
        Long idPrioridad,
        Long idEstado,
        Long idIncidenciaOrigen,
        String claveSolicitud,
        String descripcion,
        String analisisIa,
        String categoriaSugerida,
        Integer horasSla,
        Instant fechaRegistro,
        Instant fechaVencimiento,
        Instant fechaResolucion,
        Instant fechaCierre,
        Instant fechaAvisoSla,
        String motivoCancelacion,
        String justificacionCierre
) {
    public static IncidenciaEntity desdeFila(Map<String, Object> fila) {
        return new IncidenciaEntity(
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_ubicacion"),
                FilaJdbc.enteroLargo(fila, "id_reportante"),
                FilaJdbc.enteroLargo(fila, "id_tipo"),
                FilaJdbc.enteroLargo(fila, "id_prioridad"),
                FilaJdbc.enteroLargo(fila, "id_estado"),
                FilaJdbc.enteroLargo(fila, "id_incidencia_origen"),
                FilaJdbc.texto(fila, "clave_solicitud"),
                FilaJdbc.texto(fila, "descripcion"),
                FilaJdbc.texto(fila, "analisis_ia"),
                FilaJdbc.texto(fila, "categoria_sugerida"),
                FilaJdbc.entero(fila, "horas_sla"),
                FilaJdbc.instante(fila, "fecha_registro"),
                FilaJdbc.instante(fila, "fecha_vencimiento"),
                FilaJdbc.instante(fila, "fecha_resolucion"),
                FilaJdbc.instante(fila, "fecha_cierre"),
                FilaJdbc.instante(fila, "fecha_aviso_sla"),
                FilaJdbc.texto(fila, "motivo_cancelacion"),
                FilaJdbc.texto(fila, "justificacion_cierre"));
    }

    public Incidencia aModelo() {
        return new Incidencia(idIncidencia, idEmpresa, idUbicacion, idReportante, idTipo, idPrioridad, idEstado, idIncidenciaOrigen, claveSolicitud, descripcion, analisisIa, categoriaSugerida, horasSla, fechaRegistro, fechaVencimiento, fechaResolucion, fechaCierre, fechaAvisoSla, motivoCancelacion, justificacionCierre);
    }
}
