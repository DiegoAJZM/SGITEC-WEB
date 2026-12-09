package pe.edu.upt.sgitec.incidencias.domain.model;

import java.time.*;

/** Modelo de dominio de evento_pendiente, independiente de JDBC y Spring. */
public record EventoPendiente(
        Long idEvento,
        String claveEvento,
        Long idEmpresa,
        String destino,
        String tipo,
        String contenido,
        String estado,
        Integer intentos,
        Instant fecha,
        Instant proximoIntento,
        String ultimoError
) {}
