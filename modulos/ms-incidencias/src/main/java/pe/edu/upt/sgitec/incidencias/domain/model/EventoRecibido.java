package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de evento_recibido, independiente de JDBC y Spring. */
public record EventoRecibido(
        String claveEvento,
        Instant fecha
) {}
