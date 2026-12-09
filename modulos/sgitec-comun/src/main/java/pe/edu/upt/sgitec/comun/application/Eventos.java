// SGITEC WEB - Eventos
package pe.edu.upt.sgitec.comun.application;

import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import pe.edu.upt.sgitec.comun.domain.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class Eventos {
    private final RepositorioPort db;
    private final ObjectMapper json;
    
    public Eventos(RepositorioPort db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }
    
    public String json(Object o) {
        try {
            return json.writeValueAsString(o);
        } catch (Exception ex) {
            throw new IllegalArgumentException("JSON inválido", ex);
        }
    }
    
    public void emitir(Long empresa, String destino, String tipo, Map<String, Object> contenido) {
        emitirClave(UUID.randomUUID().toString(), empresa, destino, tipo, contenido);
    }
    
    public void emitirClave(String clave, Long empresa, String destino, String tipo, Map<String, Object> contenido) {
        db.cambiar("evento.insertar", m("clave", clave, "empresa", empresa, "destino", destino, "tipo", tipo, "contenido", json(contenido)));
    }
    
    public boolean recibir(String clave) {
        return db.cambiar("evento.recibir", m("clave", clave)) > 0;
    }
    
    public void auditar(Sesion s, String op, String entidad, Long id) {
        auditar(s.idEmpresa(), s.idUsuario(), op, entidad, id);
    }
    
    public void auditar(Long empresa, Long usuario, String op, String entidad, Long id) {
        db.cambiar("audit.insertar", m("empresa", empresa, "usuario", usuario, "op", op, "entidad", entidad, "id", id));
    }
    
    public void notificar(Long empresa, Long usuario, String rol, String titulo, String mensaje) {
        emitir(empresa, "identidad", "NOTIFICAR", m("usuario", usuario, "rol", rol, "titulo", titulo, "mensaje", mensaje));
    }
}
