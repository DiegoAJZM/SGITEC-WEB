package pe.edu.upt.sgitec.atenciones.domain.model;

import java.time.*;

/** Modelo de dominio de atencion, independiente de JDBC y Spring. */
public record AtencionTecnica(
        Long idAtencion,
        Long idEmpresa,
        Long idAsignacion,
        Long idTipoMantenimiento,
        String diagnostico,
        String acciones,
        String resultado,
        Boolean solucionado,
        String claveSolicitud,
        Instant fechaInicio,
        Instant fechaFin
) {}
