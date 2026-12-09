// SGITEC WEB - AtencionesUseCase
package pe.edu.upt.sgitec.atenciones.domain.ports.in;

import pe.edu.upt.sgitec.comun.domain.Sesion;
import pe.edu.upt.sgitec.atenciones.domain.model.Archivo;
import java.util.*;

public interface AtencionesUseCase {
    
    Object listar(Sesion s, Long incidencia);
    
    Object iniciar(Sesion s, long id);
    
    Object registrar(Sesion s, long id, Map<String, Object> d);
    
    Object reasignar(Sesion s, long id, Map<String, Object> d);
    
    Object catalogo(Sesion s);
    
    Object habilitar(Sesion s, long id, Map<String, Object> d);
    
    Object adjuntar(Sesion s, long incidencia, Long detalle, Long atencion, String nombre, byte[] bytes);
    
    Object evidencias(Sesion s, long incidencia, Long detalle);
    
    Archivo descargar(Sesion s, long id);
    
    Object evento(Map<String, Object> d);
    
    Object ticket(Map<String, Object> d);
    
    Object carga(Map<String, Object> d);
    Object auditoriaInterna(long idEmpresa);
}
