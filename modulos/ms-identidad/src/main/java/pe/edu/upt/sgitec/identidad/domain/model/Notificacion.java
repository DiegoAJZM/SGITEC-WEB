package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de notificacion, independiente de JDBC y Spring. */
public record Notificacion(
        Long idNotificacion,
        Long idUsuario,
        Long idEmpresa,
        String claveEvento,
        String titulo,
        String mensaje,
        String referencia,
        Instant fecha,
        Boolean leido,
        Instant fechaLectura
) {}
