package pe.edu.upt.sgitec.inventario.domain.model;

import java.time.*;

/** Modelo de dominio de bloqueo_activo, independiente de JDBC y Spring. */
public record BloqueoActivo(
        Long idBloqueo,
        Long idEmpresa,
        Long idActivo,
        Long idDetalle,
        Instant fechaInicio,
        Instant fechaFin,
        String motivo
) {}
