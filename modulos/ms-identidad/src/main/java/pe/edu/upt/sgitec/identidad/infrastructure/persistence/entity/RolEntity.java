package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Rol;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla rol; no es una entidad JPA. */
public record RolEntity(
        Long idRol,
        String codigo,
        String nombre,
        String ambito
) {
    public static RolEntity desdeFila(Map<String, Object> fila) {
        return new RolEntity(
                FilaJdbc.enteroLargo(fila, "id_rol"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "ambito"));
    }

    public Rol aModelo() {
        return new Rol(idRol, codigo, nombre, ambito);
    }
}
