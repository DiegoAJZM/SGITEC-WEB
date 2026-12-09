package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Usuario;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla usuario; no es una entidad JPA. */
public record UsuarioEntity(
        Long idUsuario,
        String nombre,
        String apellido,
        String usuario,
        String correo,
        String claveHash,
        String documento,
        Boolean activo,
        Instant fechaCreacion
) {
    public static UsuarioEntity desdeFila(Map<String, Object> fila) {
        return new UsuarioEntity(
                FilaJdbc.enteroLargo(fila, "id_usuario"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "apellido"),
                FilaJdbc.texto(fila, "usuario"),
                FilaJdbc.texto(fila, "correo"),
                FilaJdbc.texto(fila, "clave_hash"),
                FilaJdbc.texto(fila, "documento"),
                FilaJdbc.booleano(fila, "activo"),
                FilaJdbc.instante(fila, "fecha_creacion"));
    }

    public Usuario aModelo() {
        return new Usuario(idUsuario, nombre, apellido, usuario, correo, claveHash, documento, activo, fechaCreacion);
    }
    @Override
    public String toString() { return "UsuarioEntity[idUsuario=" + idUsuario + ", activo=" + activo + "]"; }
}
