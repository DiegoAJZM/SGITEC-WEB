package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de conformidad, independiente de JDBC y Spring. */
public record Conformidad(
        Long idConformidad,
        Long idEmpresa,
        Long idIncidencia,
        Long idReportante,
        Boolean conforme,
        String motivo,
        Instant fecha
) {
    public boolean aceptada() { return Boolean.TRUE.equals(conforme); }
}
