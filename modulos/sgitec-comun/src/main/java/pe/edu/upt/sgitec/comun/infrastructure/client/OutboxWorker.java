// SGITEC WEB - OutboxWorker
package pe.edu.upt.sgitec.comun.infrastructure.client;

import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class OutboxWorker {
    private final RepositorioPort db;
    private final ComunicacionPort remoto;
    
    public OutboxWorker(RepositorioPort db, ComunicacionPort remoto) {
        this.db = db;
        this.remoto = remoto;
    }
    
    @Scheduled(fixedDelay = 3000)
    public void despachar() {
        for (var e : db.listar("evento.pendientes", m())) {
            try {
                remoto.consultar(req(e, "destino"), "eventos", m("clave", e.get("clave_evento"), "empresa", e.get("id_empresa"), "tipo", e.get("tipo"), "contenido", e.get("contenido")));
                db.cambiar("evento.enviado", m("id", e.get("id_evento")));
            } catch (Exception ex) {
                db.cambiar("evento.error", m("id", e.get("id_evento"), "error", ex.getMessage()));
                break;
            }
        }
    }
}
