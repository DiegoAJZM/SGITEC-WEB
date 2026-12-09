package pe.edu.upt.sgitec.identidad.domain.model;

import java.time.*;

/** Modelo de dominio de usuario, independiente de JDBC y Spring. */
public record Usuario(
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
    public boolean habilitado() { return Boolean.TRUE.equals(activo); }
    @Override
    public String toString() { return "Usuario[idUsuario=" + idUsuario + ", activo=" + activo + "]"; }
}
