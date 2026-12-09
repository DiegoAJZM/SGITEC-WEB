package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.TecnicoEspecialidad;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla tecnico_especialidad; no es una entidad JPA. */
public record TecnicoEspecialidadEntity(
        Long idAfiliacion,
        Long idEspecialidad
) {
    public static TecnicoEspecialidadEntity desdeFila(Map<String, Object> fila) {
        return new TecnicoEspecialidadEntity(
                FilaJdbc.enteroLargo(fila, "id_afiliacion"),
                FilaJdbc.enteroLargo(fila, "id_especialidad"));
    }

    public TecnicoEspecialidad aModelo() {
        return new TecnicoEspecialidad(idAfiliacion, idEspecialidad);
    }
}
