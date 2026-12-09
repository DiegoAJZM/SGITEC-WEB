package pe.edu.upt.sgitec.inventario.domain.model;

import java.time.*;

/** Modelo de dominio de activo, independiente de JDBC y Spring. */
public record ActivoTecnologico(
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
    public boolean habilitado() { return Boolean.TRUE.equals(activo); }
    public boolean esCritico() { return "CRITICA".equals(criticidad); }
}
