package pe.edu.upt.sgitec.atenciones.domain.model;

/** Modelo de dominio de tipo_mantenimiento, independiente de JDBC y Spring. */
public record TipoMantenimiento(
        Long idTipoMantenimiento,
        String codigo,
        String nombre,
        String descripcion,
        Boolean activo
) {}
