package pe.edu.upt.sgitec.incidencias.domain.model;

/** Modelo de dominio de politica_sla, independiente de JDBC y Spring. */
public record PoliticaSla(
        Long idPolitica,
        Long idEmpresa,
        Long idPrioridad,
        Integer horasResolucion
) {}
