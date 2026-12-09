package pe.edu.upt.sgitec.inventario.domain.model;

/** Modelo de dominio de tipo_activo_empresa, independiente de JDBC y Spring. */
public record TipoActivoEmpresa(
        Long idEmpresa,
        Long idTipoActivo,
        Boolean habilitado
) {}
