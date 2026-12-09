package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.ConformidadDetalle;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla conformidad_detalle; no es una entidad JPA. */
public record ConformidadDetalleEntity(
        Long idEmpresa,
        Long idIncidencia,
        Long idConformidad,
        Long idDetalle
) {
    public static ConformidadDetalleEntity desdeFila(Map<String, Object> fila) {
        return new ConformidadDetalleEntity(
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_conformidad"),
                FilaJdbc.enteroLargo(fila, "id_detalle"));
    }

    public ConformidadDetalle aModelo() {
        return new ConformidadDetalle(idEmpresa, idIncidencia, idConformidad, idDetalle);
    }
}
