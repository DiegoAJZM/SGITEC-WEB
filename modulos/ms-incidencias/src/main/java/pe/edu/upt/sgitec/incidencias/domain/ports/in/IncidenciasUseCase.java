// SGITEC WEB - IncidenciasUseCase
package pe.edu.upt.sgitec.incidencias.domain.ports.in;

import pe.edu.upt.sgitec.comun.domain.Sesion;
import java.util.*;

public interface IncidenciasUseCase {
    
    Object catalogos(Sesion s);
    
    Object analizar(Sesion s, Map<String, Object> d);
    
    Object registrar(Sesion s, Map<String, Object> d);
    
    Object listar(Sesion s, Map<String, Object> filtro);
    
    Object detalle(Sesion s, long id);
    
    Object editar(Sesion s, long id, Map<String, Object> d);
    
    Object cancelar(Sesion s, long id, Map<String, Object> d);
    
    Object conformidad(Sesion s, long id, Map<String, Object> d);
    
    Object cerrar(Sesion s, long id, Map<String, Object> d);
    
    Object sla(Sesion s);
    
    Object configurarSla(Sesion s, Map<String, Object> d);
    
    void verificarSla();
    
    Object indicadores(Sesion s, Map<String, Object> d);
    
    Object auditoria(Sesion s);
    
    byte[] pdf(Sesion s, long id);
    
    Object internoDetalle(Map<String, Object> d);
    
    Object internoTicket(Map<String, Object> d);
    
    Object evento(Map<String, Object> d);
    
    Object asignar(Sesion s, long id);
}
