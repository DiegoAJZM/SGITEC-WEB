package pe.edu.upt.sgitec.incidencias.domain.model;

/** Modelo de dominio de tipo_incidencia, independiente de JDBC y Spring. */
public record TipoIncidencia(
        Long idTipo,
        String codigo,
        String nombre
) {}
