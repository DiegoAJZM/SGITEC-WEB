package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.Conformidad;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla conformidad; no es una entidad JPA. */
public record ConformidadEntity(
        Long idConformidad,
        Long idEmpresa,
        Long idIncidencia,
        Long idReportante,
        Boolean conforme,
        String motivo,
        Instant fecha
) {
    public static ConformidadEntity desdeFila(Map<String, Object> fila) {
        return new ConformidadEntity(
                FilaJdbc.enteroLargo(fila, "id_conformidad"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_reportante"),
                FilaJdbc.booleano(fila, "conforme"),
                FilaJdbc.texto(fila, "motivo"),
                FilaJdbc.instante(fila, "fecha"));
    }

    public Conformidad aModelo() {
        return new Conformidad(idConformidad, idEmpresa, idIncidencia, idReportante, conforme, motivo, fecha);
    }
}
