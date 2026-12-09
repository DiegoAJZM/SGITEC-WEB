package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.DetalleIncidencia;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla detalle_incidencia; no es una entidad JPA. */
public record DetalleIncidenciaEntity(
        Long idDetalle,
        Long idEmpresa,
        Long idIncidencia,
        Long idActivo,
        Boolean activo,
        String estado,
        Instant fechaResolucion
) {
    public static DetalleIncidenciaEntity desdeFila(Map<String, Object> fila) {
        return new DetalleIncidenciaEntity(
                FilaJdbc.enteroLargo(fila, "id_detalle"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_activo"),
                FilaJdbc.booleano(fila, "activo"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.instante(fila, "fecha_resolucion"));
    }

    public DetalleIncidencia aModelo() {
        return new DetalleIncidencia(idDetalle, idEmpresa, idIncidencia, idActivo, activo, estado, fechaResolucion);
    }
}
