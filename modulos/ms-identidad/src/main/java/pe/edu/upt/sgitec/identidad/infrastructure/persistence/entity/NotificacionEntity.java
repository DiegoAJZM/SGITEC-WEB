package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Notificacion;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla notificacion; no es una entidad JPA. */
public record NotificacionEntity(
        Long idNotificacion,
        Long idUsuario,
        Long idEmpresa,
        String claveEvento,
        String titulo,
        String mensaje,
        String referencia,
        Instant fecha,
        Boolean leido,
        Instant fechaLectura
) {
    public static NotificacionEntity desdeFila(Map<String, Object> fila) {
        return new NotificacionEntity(
                FilaJdbc.enteroLargo(fila, "id_notificacion"),
                FilaJdbc.enteroLargo(fila, "id_usuario"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.texto(fila, "clave_evento"),
                FilaJdbc.texto(fila, "titulo"),
                FilaJdbc.texto(fila, "mensaje"),
                FilaJdbc.texto(fila, "referencia"),
                FilaJdbc.instante(fila, "fecha"),
                FilaJdbc.booleano(fila, "leido"),
                FilaJdbc.instante(fila, "fecha_lectura"));
    }

    public Notificacion aModelo() {
        return new Notificacion(idNotificacion, idUsuario, idEmpresa, claveEvento, titulo, mensaje, referencia, fecha, leido, fechaLectura);
    }
}
