package pe.edu.upt.sgitec.incidencias.domain.model;

/** Modelo de dominio de prioridad, independiente de JDBC y Spring. */
public record Prioridad(
        Long idPrioridad,
        String codigo,
        String nombre,
        Integer nivel,
        Integer horasBase
) {}
