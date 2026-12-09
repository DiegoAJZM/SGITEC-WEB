package pe.edu.upt.sgitec.incidencias.domain.model;

/** Modelo de dominio de estado_incidencia, independiente de JDBC y Spring. */
public record EstadoIncidencia(
        Long idEstado,
        String codigo,
        String nombre
) {}
