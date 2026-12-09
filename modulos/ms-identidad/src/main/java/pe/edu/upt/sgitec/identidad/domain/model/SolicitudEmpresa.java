package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de solicitud_empresa, independiente de JDBC y Spring. */
public record SolicitudEmpresa(
        Long idSolicitud,
        Long idEmpresa,
        Long idSolicitante,
        Long idRevisor,
        String estado,
        String observacion,
        Instant fechaSolicitud,
        Instant fechaRevision
) {}
