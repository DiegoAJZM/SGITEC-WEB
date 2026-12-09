package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.Prioridad;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla prioridad; no es una entidad JPA. */
public record PrioridadEntity(
        Long idPrioridad,
        String codigo,
        String nombre,
        Integer nivel,
        Integer horasBase
) {
    public static PrioridadEntity desdeFila(Map<String, Object> fila) {
        return new PrioridadEntity(
                FilaJdbc.enteroLargo(fila, "id_prioridad"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.entero(fila, "nivel"),
                FilaJdbc.entero(fila, "horas_base"));
    }

    public Prioridad aModelo() {
        return new Prioridad(idPrioridad, codigo, nombre, nivel, horasBase);
    }
}
