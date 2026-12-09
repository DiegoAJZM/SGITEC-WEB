package pe.edu.upt.sgitec.atenciones.domain.model;

/** Modelo de dominio de tipo_mantenimiento_empresa, independiente de JDBC y Spring. */
public record TipoMantenimientoEmpresa(
        Long idEmpresa,
        Long idTipoMantenimiento,
        Boolean habilitado
) {}
