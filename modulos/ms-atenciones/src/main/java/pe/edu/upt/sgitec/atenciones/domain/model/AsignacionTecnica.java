package pe.edu.upt.sgitec.atenciones.domain.model;

import java.time.*;

/** Modelo de dominio de asignacion, independiente de JDBC y Spring. */
public record AsignacionTecnica(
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
    public boolean vigente() { return "ASIGNADA".equals(estado) || "EN_ATENCION".equals(estado); }
}
