package pe.edu.upt.sgitec.atenciones.domain.model;

import java.time.*;

/** Modelo de dominio de evidencia, independiente de JDBC y Spring. */
public record Evidencia(
        Long idEvidencia,
        Long idEmpresa,
        Long idIncidencia,
        Long idDetalle,
        Long idAtencion,
        Long idSubidoPor,
        String nombreOriginal,
        String claveAlmacenamiento,
        String tipoMime,
        Long tamanoBytes,
        String sha256,
        Instant fechaSubida,
        Boolean activo
) {}
