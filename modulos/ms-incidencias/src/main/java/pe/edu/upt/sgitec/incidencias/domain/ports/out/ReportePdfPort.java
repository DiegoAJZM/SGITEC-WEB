// SGITEC WEB - ReportePdfPort
package pe.edu.upt.sgitec.incidencias.domain.ports.out;

import java.util.*;

public interface ReportePdfPort {
    
    byte[] generar(Map<String, Object> datos);
}
