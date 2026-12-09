package pe.edu.upt.sgitec.identidad.domain.model;

/** Modelo de dominio de tecnico_especialidad, independiente de JDBC y Spring. */
public record TecnicoEspecialidad(
        Long idAfiliacion,
        Long idEspecialidad
) {}
