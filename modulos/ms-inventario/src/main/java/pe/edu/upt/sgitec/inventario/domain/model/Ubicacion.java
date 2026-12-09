package pe.edu.upt.sgitec.inventario.domain.model;

import java.time.*;

/** Modelo de dominio de ubicacion, independiente de JDBC y Spring. */
public record Ubicacion(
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
    public boolean habilitada() { return Boolean.TRUE.equals(activo); }
    public boolean esSede() { return "SEDE".equals(tipo); }
}
