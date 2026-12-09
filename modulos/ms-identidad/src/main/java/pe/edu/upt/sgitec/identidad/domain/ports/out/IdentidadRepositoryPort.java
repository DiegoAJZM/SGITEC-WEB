package pe.edu.upt.sgitec.identidad.domain.ports.out;

import pe.edu.upt.sgitec.identidad.domain.model.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import java.util.Map;

/** Contrato de persistencia local. Las operaciones tipadas requieren filas completas;
 * las proyecciones REST y operaciones de escritura conservan el contrato común. */
public interface IdentidadRepositoryPort extends RepositorioPort {
    Usuario buscarUsuarioPorLogin(Map<String, Object> parametros);

    SolicitudEmpresa bloquearSolicitudPendiente(Map<String, Object> parametros);

    Empresa bloquearEmpresaGestionable(Map<String, Object> parametros);
}
