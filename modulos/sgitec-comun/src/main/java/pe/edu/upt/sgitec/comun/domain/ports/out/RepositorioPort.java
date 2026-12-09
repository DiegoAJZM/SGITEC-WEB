// SGITEC WEB - RepositorioPort
package pe.edu.upt.sgitec.comun.domain.ports.out;

import java.util.*;

public interface RepositorioPort {
    
    List<Map<String, Object>> listar(String operacion, Map<String, Object> parametros);
    
    default Map<String, Object> buscar(String operacion, Map<String, Object> parametros) {
        var l = listar(operacion, parametros);
        return l.isEmpty() ? null : l.getFirst();
    }
    
    default Map<String, Object> exigir(String operacion, Map<String, Object> parametros) {
        var r = buscar(operacion, parametros);
        if (r == null) throw new pe.edu.upt.sgitec.comun.domain.Problema(404, "Registro no disponible");
        return r;
    }
    
    int cambiar(String operacion, Map<String, Object> parametros);
    
    default long insertar(String operacion, Map<String, Object> parametros) {
        return ((Number)exigir(operacion, parametros).values().iterator().next()).longValue();
    }
}
