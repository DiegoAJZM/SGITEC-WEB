package pe.edu.upt.sgitec.identidad.domain.model;

/** Modelo de dominio de usuario_rol_global, independiente de JDBC y Spring. */
public record UsuarioRolGlobal(
        Long idUsuario,
        Long idRol
) {}
