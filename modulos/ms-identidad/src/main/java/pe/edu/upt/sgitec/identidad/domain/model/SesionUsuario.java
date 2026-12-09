package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de sesion, independiente de JDBC y Spring. */
public record SesionUsuario(
        Long idSesion,
        Long idUsuario,
        Long idEmpresa,
        Long idAfiliacion,
        String jti,
        Instant fechaInicio,
        Instant fechaExpiracion,
        Instant fechaRevocacion
) {}
