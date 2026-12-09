package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Especialidad;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla especialidad; no es una entidad JPA. */
public record EspecialidadEntity(
        Long idEspecialidad,
        String codigo,
        String nombre,
        Boolean activo
) {
    public static EspecialidadEntity desdeFila(Map<String, Object> fila) {
        return new EspecialidadEntity(
                FilaJdbc.enteroLargo(fila, "id_especialidad"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.booleano(fila, "activo"));
    }

    public Especialidad aModelo() {
        return new Especialidad(idEspecialidad, codigo, nombre, activo);
    }
}
