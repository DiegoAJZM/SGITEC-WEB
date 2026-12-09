package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.atenciones.domain.model.TipoMantenimientoEmpresa;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tipo_mantenimiento_empresa; no es una entidad JPA. */
public record TipoMantenimientoEmpresaEntity(
        Long idEmpresa,
        Long idTipoMantenimiento,
        Boolean habilitado
) {
    public static TipoMantenimientoEmpresaEntity desdeFila(Map<String, Object> fila) {
        return new TipoMantenimientoEmpresaEntity(
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_tipo_mantenimiento"),
                FilaJdbc.booleano(fila, "habilitado"));
    }

    public TipoMantenimientoEmpresa aModelo() {
        return new TipoMantenimientoEmpresa(idEmpresa, idTipoMantenimiento, habilitado);
    }
}
