package pe.edu.upt.sgitec.inventario.domain.model;

/** Modelo de dominio de tipo_activo, independiente de JDBC y Spring. */
public record TipoActivo(
        Long idTipoActivo,
        String codigo,
        String nombre,
        String descripcion,
        Boolean activo
) {}
