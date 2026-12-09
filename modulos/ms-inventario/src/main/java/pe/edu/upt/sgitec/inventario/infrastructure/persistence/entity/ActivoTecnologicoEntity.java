package pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.inventario.domain.model.ActivoTecnologico;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla activo; no es una entidad JPA. */
public record ActivoTecnologicoEntity(
        Long idActivo,
        Long idEmpresa,
        Long idUbicacion,
        Long idTipoActivo,
        String codigo,
        String nombre,
        String marca,
        String modelo,
        String numeroSerie,
        LocalDate fechaAdquisicion,
        String caracteristicas,
        String criticidad,
        String estado,
        Boolean activo,
        Instant fechaCreacion
) {
    public static ActivoTecnologicoEntity desdeFila(Map<String, Object> fila) {
        return new ActivoTecnologicoEntity(
                FilaJdbc.enteroLargo(fila, "id_activo"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_ubicacion"),
                FilaJdbc.enteroLargo(fila, "id_tipo_activo"),
                FilaJdbc.texto(fila, "codigo"),
                FilaJdbc.texto(fila, "nombre"),
                FilaJdbc.texto(fila, "marca"),
                FilaJdbc.texto(fila, "modelo"),
                FilaJdbc.texto(fila, "numero_serie"),
                FilaJdbc.fecha(fila, "fecha_adquisicion"),
                FilaJdbc.texto(fila, "caracteristicas"),
                FilaJdbc.texto(fila, "criticidad"),
                FilaJdbc.texto(fila, "estado"),
                FilaJdbc.booleano(fila, "activo"),
                FilaJdbc.instante(fila, "fecha_creacion"));
    }

    public ActivoTecnologico aModelo() {
        return new ActivoTecnologico(idActivo, idEmpresa, idUbicacion, idTipoActivo, codigo, nombre, marca, modelo, numeroSerie, fechaAdquisicion, caracteristicas, criticidad, estado, activo, fechaCreacion);
    }
}
