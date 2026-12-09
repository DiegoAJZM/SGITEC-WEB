package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de afiliacion, independiente de JDBC y Spring. */
public record Afiliacion(
        Long idAfiliacion,
        Long idEmpresa,
        Long idUsuario,
        Long idRol,
        String estado,
        Instant fechaCreacion
) {}
