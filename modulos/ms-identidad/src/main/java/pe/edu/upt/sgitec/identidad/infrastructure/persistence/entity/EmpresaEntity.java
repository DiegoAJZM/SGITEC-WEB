package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.Empresa;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla empresa; no es una entidad JPA. */
public record EmpresaEntity(
        Long idEmpresa,
        String ruc,
        String razonSocial,
        String correo,
        String tipoEmpresa,
        String estado,
        Instant fechaCreacion
) {
    public static EmpresaEntity desdeFila(Map<String, Object> fila) {
        return new EmpresaEntity(
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.texto(fila, "ruc"),
                FilaJdbc.texto(fila, "razon_social"),
                FilaJdbc.texto(fila, "correo"),
                FilaJdbc.texto(fila, "tipo_empresa"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.instante(fila, "fecha_creacion"));
    }

    public Empresa aModelo() {
        return new Empresa(idEmpresa, ruc, razonSocial, correo, tipoEmpresa, estado, fechaCreacion);
    }
}
