// SGITEC WEB - AnalisisService
package pe.edu.upt.sgitec.ia.application.service;

import pe.edu.upt.sgitec.ia.domain.model.SolicitudAnalisis;
import pe.edu.upt.sgitec.ia.domain.model.ResultadoAnalisis;
import pe.edu.upt.sgitec.ia.domain.ports.in.AnalizarIncidenciaUseCase;
import pe.edu.upt.sgitec.ia.domain.ports.out.ProveedorIAPort;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import java.util.*;

@Service
public class AnalisisService implements AnalizarIncidenciaUseCase {
    private final boolean enabled;
    private final ProveedorIAPort proveedor;
    
    public AnalisisService(ProveedorIAPort proveedor, @Value("${sgitec.ia.enabled:false}")
    boolean enabled) {
        this.proveedor = proveedor;
        this.enabled = enabled;
    }
    
    public ResultadoAnalisis analizar(SolicitudAnalisis solicitud) {
        if (!enabled) return new ResultadoAnalisis(false, null, null, List.of(), List.of(), "IA desactivada. Selecciona la categoría manualmente.");
        return proveedor.analizar(solicitud);
    }
}
