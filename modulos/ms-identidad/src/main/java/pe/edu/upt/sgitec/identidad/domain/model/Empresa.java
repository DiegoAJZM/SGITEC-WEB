package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de empresa, independiente de JDBC y Spring. */
public record Empresa(
        Long idEmpresa,
        String ruc,
        String razonSocial,
        String correo,
        String tipoEmpresa,
        String estado,
        Instant fechaCreacion
) {}
