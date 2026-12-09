package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de historial_estado, independiente de JDBC y Spring. */
public record HistorialEstado(
        Long idHistorial,
        Long idEmpresa,
        Long idIncidencia,
        Long idEstadoAnterior,
        Long idEstadoNuevo,
        Long idActor,
        String motivo,
        Instant fecha
) {}
