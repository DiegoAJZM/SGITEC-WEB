package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.incidencias.domain.model.EventoRecibido;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla evento_recibido; no es una entidad JPA. */
public record EventoRecibidoEntity(
        String claveEvento,
        Instant fecha
) {
    public static EventoRecibidoEntity desdeFila(Map<String, Object> fila) {
        return new EventoRecibidoEntity(
                FilaJdbc.texto(fila, "clave_evento"),
                FilaJdbc.instante(fila, "fecha"));
    }

    public EventoRecibido aModelo() {
        return new EventoRecibido(claveEvento, fecha);
    }
}
