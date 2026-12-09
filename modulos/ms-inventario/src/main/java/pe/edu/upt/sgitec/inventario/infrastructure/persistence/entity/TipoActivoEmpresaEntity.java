package pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.inventario.domain.model.TipoActivoEmpresa;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tipo_activo_empresa; no es una entidad JPA. */
public record TipoActivoEmpresaEntity(
        Long idEmpresa,
        Long idTipoActivo,
        Boolean habilitado
) {
    public static TipoActivoEmpresaEntity desdeFila(Map<String, Object> fila) {
        return new TipoActivoEmpresaEntity(
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_tipo_activo"),
                FilaJdbc.booleano(fila, "habilitado"));
    }

    public TipoActivoEmpresa aModelo() {
        return new TipoActivoEmpresa(idEmpresa, idTipoActivo, habilitado);
    }
}
