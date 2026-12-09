package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.atenciones.domain.model.TipoMantenimiento;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tipo_mantenimiento; no es una entidad JPA. */
public record TipoMantenimientoEntity(
        Long idTipoMantenimiento,
        String codigo,
        String nombre,
        String descripcion,
        Boolean activo
) {
    public static TipoMantenimientoEntity desdeFila(Map<String, Object> fila) {
        return new TipoMantenimientoEntity(
                FilaJdbc.enteroLargo(fila, "id_tipo_mantenimiento"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "descripcion"),
                FilaJdbc.booleano(fila, "activo"));
    }

    public TipoMantenimiento aModelo() {
        return new TipoMantenimiento(idTipoMantenimiento, codigo, nombre, descripcion, activo);
    }
}
