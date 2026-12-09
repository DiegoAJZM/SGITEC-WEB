package pe.edu.upt.sgitec.identidad.domain.model;

/** Modelo de dominio de especialidad, independiente de JDBC y Spring. */
public record Especialidad(
        Long idEspecialidad,
        String codigo,
        String nombre,
        Boolean activo
) {}
