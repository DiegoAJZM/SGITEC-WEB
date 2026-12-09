package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.TipoIncidencia;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tipo_incidencia; no es una entidad JPA. */
public record TipoIncidenciaEntity(
        Long idTipo,
        String codigo,
        String nombre
) {
    public static TipoIncidenciaEntity desdeFila(Map<String, Object> fila) {
        return new TipoIncidenciaEntity(
                FilaJdbc.enteroLargo(fila, "id_tipo"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"));
    }

    public TipoIncidencia aModelo() {
        return new TipoIncidencia(idTipo, codigo, nombre);
    }
}
