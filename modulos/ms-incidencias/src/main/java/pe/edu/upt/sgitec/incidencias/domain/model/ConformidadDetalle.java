package pe.edu.upt.sgitec.incidencias.domain.model;

/** Modelo de dominio de conformidad_detalle, independiente de JDBC y Spring. */
public record ConformidadDetalle(
        Long idEmpresa,
        Long idIncidencia,
        Long idConformidad,
        Long idDetalle
) {}
