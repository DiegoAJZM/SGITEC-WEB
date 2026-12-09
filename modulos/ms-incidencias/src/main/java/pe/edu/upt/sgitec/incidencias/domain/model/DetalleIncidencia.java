package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de detalle_incidencia, independiente de JDBC y Spring. */
public record DetalleIncidencia(
        Long idDetalle,
        Long idEmpresa,
        Long idIncidencia,
        Long idActivo,
        Boolean activo,
        String estado,
        Instant fechaResolucion
) {
    public boolean pendiente() { return "PENDIENTE".equals(estado); }
}
