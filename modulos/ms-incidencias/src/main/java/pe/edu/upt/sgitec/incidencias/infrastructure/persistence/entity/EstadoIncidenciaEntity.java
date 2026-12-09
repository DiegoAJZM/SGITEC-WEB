package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.EstadoIncidencia;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla estado_incidencia; no es una entidad JPA. */
public record EstadoIncidenciaEntity(
        Long idEstado,
        String codigo,
        String nombre
) {
    public static EstadoIncidenciaEntity desdeFila(Map<String, Object> fila) {
        return new EstadoIncidenciaEntity(
                FilaJdbc.enteroLargo(fila, "id_estado"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"));
    }

    public EstadoIncidencia aModelo() {
        return new EstadoIncidencia(idEstado, codigo, nombre);
    }
}
