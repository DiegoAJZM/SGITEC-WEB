package pe.edu.upt.sgitec.identidad.domain.model;

/** Modelo de dominio de rol, independiente de JDBC y Spring. */
public record Rol(
        Long idRol,
        String codigo,
        String nombre,
        String ambito
) {}
