// SGITEC WEB - ProveedorIAPort
package pe.edu.upt.sgitec.ia.domain.ports.out;

import pe.edu.upt.sgitec.ia.domain.model.ResultadoAnalisis;
import pe.edu.upt.sgitec.ia.domain.model.SolicitudAnalisis;

public interface ProveedorIAPort {
    
    ResultadoAnalisis analizar(SolicitudAnalisis solicitud);
}
