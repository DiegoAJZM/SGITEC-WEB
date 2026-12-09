package pe.edu.upt.sgitec.atenciones.domain.ports.out;

import pe.edu.upt.sgitec.atenciones.domain.model.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import java.util.Map;

/** Contrato de persistencia local. Las operaciones tipadas requieren filas completas;
 * las proyecciones REST y operaciones de escritura conservan el contrato común. */
public interface AtencionesRepositoryPort extends RepositorioPort {
    AsignacionTecnica bloquearAsignacion(Map<String, Object> parametros);

    AtencionTecnica buscarAtencionAbierta(Map<String, Object> parametros);

    AtencionTecnica exigirAtencionAbierta(Map<String, Object> parametros);

    AtencionTecnica buscarAtencionPorClave(Map<String, Object> parametros);

    Evidencia exigirEvidenciaActiva(Map<String, Object> parametros);
}
