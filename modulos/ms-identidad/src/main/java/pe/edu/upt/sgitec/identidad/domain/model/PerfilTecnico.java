package pe.edu.upt.sgitec.identidad.domain.model;

/** Modelo de dominio de perfil_tecnico, independiente de JDBC y Spring. */
public record PerfilTecnico(
        Long idAfiliacion,
        Boolean disponible
) {}
