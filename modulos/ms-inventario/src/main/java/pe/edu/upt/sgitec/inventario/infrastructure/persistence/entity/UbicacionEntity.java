package pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.inventario.domain.model.Ubicacion;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla ubicacion; no es una entidad JPA. */
public record UbicacionEntity(
        Long idUbicacion,
        Long idEmpresa,
        Long idSede,
        String codigo,
        String nombre,
        String tipo,
        String direccion,
        Boolean activo,
        Instant fechaCreacion
) {
    public static UbicacionEntity desdeFila(Map<String, Object> fila) {
        return new UbicacionEntity(
                FilaJdbc.enteroLargo(fila, "id_ubicacion"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_sede"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "tipo"),
                FilaJdbc.texto(fila, "direccion"),
                FilaJdbc.booleano(fila, "activo"),
                FilaJdbc.instante(fila, "fecha_creacion"));
    }

    public Ubicacion aModelo() {
        return new Ubicacion(idUbicacion, idEmpresa, idSede, codigo, nombre, tipo, direccion, activo, fechaCreacion);
    }
}
