package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Afiliacion;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla afiliacion; no es una entidad JPA. */
public record AfiliacionEntity(
        Long idAfiliacion,
        Long idEmpresa,
        Long idUsuario,
        Long idRol,
        String estado,
        Instant fechaCreacion
) {
    public static AfiliacionEntity desdeFila(Map<String, Object> fila) {
        return new AfiliacionEntity(
                FilaJdbc.enteroLargo(fila, "id_afiliacion"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_usuario"),
                FilaJdbc.enteroLargo(fila, "id_rol"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.instante(fila, "fecha_creacion"));
    }

    public Afiliacion aModelo() {
        return new Afiliacion(idAfiliacion, idEmpresa, idUsuario, idRol, estado, fechaCreacion);
    }
}
