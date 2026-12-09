// SGITEC WEB - ArchivoInventarioPort
package pe.edu.upt.sgitec.inventario.domain.ports.out;

import java.util.*;

public interface ArchivoInventarioPort {
    
    List<Map<String, Object>> leer(byte[] archivo, String nombre);
    
    byte[] csv(List<Map<String, Object>> filas);
}
