// SGITEC WEB - InventarioUseCase
package pe.edu.upt.sgitec.inventario.domain.ports.in;

import pe.edu.upt.sgitec.comun.domain.Sesion;
import java.util.*;

public interface InventarioUseCase {
    
    Object ubicaciones(Sesion s);
    
    Object guardarUbicacion(Sesion s, Long id, Map<String, Object> d);
    
    Object estadoUbicacion(Sesion s, long id, Map<String, Object> d);
    
    Object activos(Sesion s, Long ubicacion);
    
    Object guardarActivo(Sesion s, Long id, Map<String, Object> d);
    
    Object estadoActivo(Sesion s, long id, Map<String, Object> d);
    
    Object catalogo(Sesion s);
    
    Object habilitar(Sesion s, long id, Map<String, Object> d);
    
    Object importar(Sesion s, byte[] archivo, String nombre);
    
    byte[] exportar(Sesion s);
    
    byte[] plantilla(Sesion s);
    
    Object validarActivos(Map<String, Object> d);
    
    Object evento(Map<String, Object> d);
    Object auditoriaInterna(long idEmpresa);
}
