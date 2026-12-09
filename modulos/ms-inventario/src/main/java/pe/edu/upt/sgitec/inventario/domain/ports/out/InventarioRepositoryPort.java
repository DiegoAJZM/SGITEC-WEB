package pe.edu.upt.sgitec.inventario.domain.ports.out;

import pe.edu.upt.sgitec.inventario.domain.model.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import java.util.Map;

/** Contrato de persistencia local. Las operaciones tipadas requieren filas completas;
 * las proyecciones REST y operaciones de escritura conservan el contrato común. */
public interface InventarioRepositoryPort extends RepositorioPort {
    Ubicacion bloquearUbicacion(Map<String, Object> parametros);

    ActivoTecnologico bloquearActivo(Map<String, Object> parametros);

    Ubicacion exigirUbicacionPorCodigo(Map<String, Object> parametros);

    Ubicacion buscarUbicacionPorCodigo(Map<String, Object> parametros);
}
