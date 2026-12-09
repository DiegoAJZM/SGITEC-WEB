package pe.edu.upt.sgitec.incidencias.domain.ports.out;

import pe.edu.upt.sgitec.incidencias.domain.model.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import java.util.List;
import java.util.Map;

/** Contrato de persistencia local. Las operaciones tipadas requieren filas completas;
 * las proyecciones REST y operaciones de escritura conservan el contrato común. */
public interface IncidenciasRepositoryPort extends RepositorioPort {
    Incidencia buscarIncidenciaPorClave(Map<String, Object> parametros);

    Incidencia exigirIncidenciaPorClave(Map<String, Object> parametros);

    TipoIncidencia exigirTipoPorCodigo(Map<String, Object> parametros);

    Prioridad exigirPrioridadPorCodigo(Map<String, Object> parametros);

    Conformidad buscarUltimaConformidad(Map<String, Object> parametros);

    List<DetalleIncidencia> listarDetalles(Map<String, Object> parametros);
}
