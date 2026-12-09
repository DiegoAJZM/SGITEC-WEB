package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.SesionUsuario;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla sesion; no es una entidad JPA. */
public record SesionUsuarioEntity(
        Long idSesion,
        Long idUsuario,
        Long idEmpresa,
        Long idAfiliacion,
        String jti,
        Instant fechaInicio,
        Instant fechaExpiracion,
        Instant fechaRevocacion
) {
    public static SesionUsuarioEntity desdeFila(Map<String, Object> fila) {
        return new SesionUsuarioEntity(
                FilaJdbc.enteroLargo(fila, "id_sesion"),
                FilaJdbc.enteroLargo(fila, "id_usuario"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_afiliacion"),
                FilaJdbc.texto(fila, "jti"),
                FilaJdbc.instante(fila, "fecha_inicio"),
                FilaJdbc.instante(fila, "fecha_expiracion"),
                FilaJdbc.instante(fila, "fecha_revocacion"));
    }

    public SesionUsuario aModelo() {
        return new SesionUsuario(idSesion, idUsuario, idEmpresa, idAfiliacion, jti, fechaInicio, fechaExpiracion, fechaRevocacion);
    }
}
