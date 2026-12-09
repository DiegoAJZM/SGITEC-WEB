package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity;

import java.time.*;

import java.util.Map;
import pe.edu.upt.sgitec.atenciones.domain.model.Evidencia;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla evidencia; no es una entidad JPA. */
public record EvidenciaEntity(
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
) {
    public static EvidenciaEntity desdeFila(Map<String, Object> fila) {
        return new EvidenciaEntity(
                FilaJdbc.enteroLargo(fila, "id_evidencia"),
                FilaJdbc.enteroLargo(fila, "id_empresa"),
                FilaJdbc.enteroLargo(fila, "id_incidencia"),
                FilaJdbc.enteroLargo(fila, "id_detalle"),
                FilaJdbc.enteroLargo(fila, "id_atencion"),
                FilaJdbc.enteroLargo(fila, "id_subido_por"),
                FilaJdbc.texto(fila, "nombre_original"),
                FilaJdbc.texto(fila, "clave_almacenamiento"),
                FilaJdbc.texto(fila, "tipo_mime"),
                FilaJdbc.enteroLargo(fila, "tamano_bytes"),
                FilaJdbc.texto(fila, "sha256"),
                FilaJdbc.instante(fila, "fecha_subida"),
                FilaJdbc.booleano(fila, "activo"));
    }

    public Evidencia aModelo() {
        return new Evidencia(idEvidencia, idEmpresa, idIncidencia, idDetalle, idAtencion, idSubidoPor, nombreOriginal, claveAlmacenamiento, tipoMime, tamanoBytes, sha256, fechaSubida, activo);
    }
}
