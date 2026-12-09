package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.atenciones.domain.model.AtencionTecnica;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla atencion; no es una entidad JPA. */
public record AtencionTecnicaEntity(
        Long idAtencion,
        Long idEmpresa,
        Long idAsignacion,
        Long idTipoMantenimiento,
        String diagnostico,
        String acciones,
        String resultado,
        Boolean solucionado,
        String claveSolicitud,
        Instant fechaInicio,
        Instant fechaFin
) {
    public static AtencionTecnicaEntity desdeFila(Map<String, Object> fila) {
        return new AtencionTecnicaEntity(
                FilaJdbc.enteroLargo(fila, "id_atencion"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_asignacion"),
                FilaJdbc.enteroLargo(fila, "id_tipo_mantenimiento"),
                FilaJdbc.texto(fila, "diagnostico"),
                FilaJdbc.texto(fila, "acciones"),
                FilaJdbc.texto(fila, "resultado"),
                FilaJdbc.booleano(fila, "solucionado"),
                FilaJdbc.texto(fila, "clave_solicitud"),
                FilaJdbc.instante(fila, "fecha_inicio"),
                FilaJdbc.instante(fila, "fecha_fin"));
    }

    public AtencionTecnica aModelo() {
        return new AtencionTecnica(idAtencion, idEmpresa, idAsignacion, idTipoMantenimiento, diagnostico, acciones, resultado, solucionado, claveSolicitud, fechaInicio, fechaFin);
    }
}
