package pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.inventario.domain.model.TipoActivo;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tipo_activo; no es una entidad JPA. */
public record TipoActivoEntity(
        Long idTipoActivo,
        String codigo,
        String nombre,
        String descripcion,
        Boolean activo
) {
    public static TipoActivoEntity desdeFila(Map<String, Object> fila) {
        return new TipoActivoEntity(
                FilaJdbc.enteroLargo(fila, "id_tipo_activo"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "descripcion"),
                FilaJdbc.booleano(fila, "activo"));
    }

    public TipoActivo aModelo() {
        return new TipoActivo(idTipoActivo, codigo, nombre, descripcion, activo);
    }
}
