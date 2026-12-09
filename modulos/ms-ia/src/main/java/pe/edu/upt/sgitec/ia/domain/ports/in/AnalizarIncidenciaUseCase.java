// SGITEC WEB - AnalizarIncidenciaUseCase
package pe.edu.upt.sgitec.ia.domain.ports.in;

import pe.edu.upt.sgitec.ia.domain.model.ResultadoAnalisis;
import pe.edu.upt.sgitec.ia.domain.model.SolicitudAnalisis;

public interface AnalizarIncidenciaUseCase {
    
    ResultadoAnalisis analizar(SolicitudAnalisis solicitud);
}
