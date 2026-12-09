package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de incidencia, independiente de JDBC y Spring. */
public record Incidencia(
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
) {}
