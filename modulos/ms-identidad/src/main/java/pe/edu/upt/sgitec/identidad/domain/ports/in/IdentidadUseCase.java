// SGITEC WEB - IdentidadUseCase
package pe.edu.upt.sgitec.identidad.domain.ports.in;

import java.util.*;
import pe.edu.upt.sgitec.comun.domain.Sesion;

public interface IdentidadUseCase {
    
    Object login(Map<String, Object> datos);
    
    Map<String, Object> contexto(String token);
    
    Object perfil(Sesion s);
    Object guardarApariencia(Sesion s, Map<String, Object> datos);
    Object whatsapp(Sesion s, Map<String, Object> datos);
    Object nombreInterno(Map<String, Object> datos);
    
    Object cambiarClave(Sesion s, String token, Map<String, Object> datos);
    
    Object cambiarEmpresa(Sesion s, String token, Map<String, Object> datos);
    
    Object salir(String token);
    
    Object solicitar(Map<String, Object> datos);
    
    Object empresas(Sesion s);
    
    Object resolver(Sesion s, long id, Map<String, Object> datos);
    
    Object tipoEmpresa(Sesion s, long id, Map<String, Object> datos);

    Object estadoEmpresa(Sesion s, long id, Map<String, Object> datos);
    
    Object personal(Sesion s);
    
    Object guardarPersonal(Sesion s, Long id, Map<String, Object> datos);
    
    Object estadoPersonal(Sesion s, long id, Map<String, Object> datos);
    
    Object especialidades(Sesion s);
    
    Object notificaciones(Sesion s);
    
    Object leer(Sesion s, long id);
    
    Object candidatos(Map<String, Object> datos);
    
    Object evento(Map<String, Object> datos);
    Object auditoriaInterna(long idEmpresa);
    Object auditoria(Sesion s);
}
