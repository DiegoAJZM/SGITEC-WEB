package pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.inventario.domain.model.BloqueoActivo;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla bloqueo_activo; no es una entidad JPA. */
public record BloqueoActivoEntity(
        Long idBloqueo,
        Long idEmpresa,
        Long idActivo,
        Long idDetalle,
        Instant fechaInicio,
        Instant fechaFin,
        String motivo
) {
    public static BloqueoActivoEntity desdeFila(Map<String, Object> fila) {
        return new BloqueoActivoEntity(
                FilaJdbc.enteroLargo(fila, "id_bloqueo"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_activo"),
                FilaJdbc.enteroLargo(fila, "id_detalle"),
                FilaJdbc.instante(fila, "fecha_inicio"),
                FilaJdbc.instante(fila, "fecha_fin"),
                FilaJdbc.texto(fila, "motivo"));
    }

    public BloqueoActivo aModelo() {
        return new BloqueoActivo(idBloqueo, idEmpresa, idActivo, idDetalle, fechaInicio, fechaFin, motivo);
    }
}
