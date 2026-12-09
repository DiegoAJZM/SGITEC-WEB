package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.EventoPendiente;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla evento_pendiente; no es una entidad JPA. */
public record EventoPendienteEntity(
        Long idEvento,
        String claveEvento,
        Long idEmpresa,
        String destino,
        String tipo,
        String contenido,
        String estado,
        Integer intentos,
        Instant fecha,
        Instant proximoIntento,
        String ultimoError
) {
    public static EventoPendienteEntity desdeFila(Map<String, Object> fila) {
        return new EventoPendienteEntity(
                FilaJdbc.enteroLargo(fila, "id_evento"),
                FilaJdbc.texto(fila, "clave_evento"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.texto(fila, "destino"),
                FilaJdbc.texto(fila, "tipo"),
                FilaJdbc.texto(fila, "contenido"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.entero(fila, "intentos"),
                FilaJdbc.instante(fila, "fecha"),
                FilaJdbc.instante(fila, "proximo_intento"),
                FilaJdbc.texto(fila, "ultimo_error"));
    }

    public EventoPendiente aModelo() {
        return new EventoPendiente(idEvento, claveEvento, idEmpresa, destino, tipo, contenido, estado, intentos, fecha, proximoIntento, ultimoError);
    }
}
