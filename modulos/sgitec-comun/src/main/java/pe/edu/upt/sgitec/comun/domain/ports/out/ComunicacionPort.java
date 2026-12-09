// SGITEC WEB - ComunicacionPort
package pe.edu.upt.sgitec.comun.domain.ports.out;

import java.util.*;

public interface ComunicacionPort {
    
    Map<String, Object> consultar(String servicio, String ruta, Map<String, Object> datos);
    
    List<Map<String, Object>> listar(String servicio, String ruta, Map<String, Object> datos);
}
