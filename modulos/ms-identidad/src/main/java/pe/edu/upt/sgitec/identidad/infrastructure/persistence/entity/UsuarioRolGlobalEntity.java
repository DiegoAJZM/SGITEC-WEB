package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.UsuarioRolGlobal;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla usuario_rol_global; no es una entidad JPA. */
public record UsuarioRolGlobalEntity(
        Long idUsuario,
        Long idRol
) {
    public static UsuarioRolGlobalEntity desdeFila(Map<String, Object> fila) {
        return new UsuarioRolGlobalEntity(
                FilaJdbc.enteroLargo(fila, "id_usuario"),
                FilaJdbc.enteroLargo(fila, "id_rol"));
    }

    public UsuarioRolGlobal aModelo() {
        return new UsuarioRolGlobal(idUsuario, idRol);
    }
}
