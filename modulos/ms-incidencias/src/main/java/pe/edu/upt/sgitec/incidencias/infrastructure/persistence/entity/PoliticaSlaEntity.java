package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.PoliticaSla;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla politica_sla; no es una entidad JPA. */
public record PoliticaSlaEntity(
        Long idPolitica,
        Long idEmpresa,
        Long idPrioridad,
        Integer horasResolucion
) {
    public static PoliticaSlaEntity desdeFila(Map<String, Object> fila) {
        return new PoliticaSlaEntity(
                FilaJdbc.enteroLargo(fila, "id_politica"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_prioridad"),
                FilaJdbc.entero(fila, "horas_resolucion"));
    }

    public PoliticaSla aModelo() {
        return new PoliticaSla(idPolitica, idEmpresa, idPrioridad, horasResolucion);
    }
}
