// SGITEC WEB - IncidenciasController
package pe.edu.upt.sgitec.incidencias.infrastructure.web;

import pe.edu.upt.sgitec.incidencias.domain.ports.in.IncidenciasUseCase;
import pe.edu.upt.sgitec.comun.infrastructure.security.Acceso;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;

@RestController
public class IncidenciasController {
    private final IncidenciasUseCase caso;
    private final Acceso acceso;
    
    public IncidenciasController(IncidenciasUseCase caso, Acceso acceso) {
        this.caso = caso;
        this.acceso = acceso;
    }
    
    @GetMapping("/api/incidencias/catalogos")
    public Object catalogos() {
        return caso.catalogos(acceso.sesion());
    }
    
    @PostMapping("/api/incidencias/analizar")
    public Object analizar(@RequestBody
    Map<String, Object> d) {
        return caso.analizar(acceso.sesion(), d);
    }
    
    @PostMapping("/api/incidencias")
    public Object registrar(@RequestBody
    Map<String, Object> d) {
        return caso.registrar(acceso.sesion(), d);
    }
    
    @GetMapping("/api/incidencias")
    public Object listar(@RequestParam
    Map<String, Object> d) {
        return caso.listar(acceso.sesion(), d);
    }
    
    @GetMapping("/api/incidencias/{id}")
    public Object detalle(@PathVariable
    long id) {
        return caso.detalle(acceso.sesion(), id);
    }
    
    @PutMapping("/api/incidencias/{id}")
    public Object editar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.editar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/incidencias/{id}/cancelar")
    public Object cancelar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.cancelar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/incidencias/{id}/conformidad")
    public Object conformidad(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.conformidad(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/incidencias/{id}/cerrar")
    public Object cerrar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.cerrar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/incidencias/{id}/asignar")
    public Object asignar(@PathVariable
    long id) {
        return caso.asignar(acceso.sesion(), id);
    }
    
    @GetMapping("/api/incidencias/sla")
    public Object sla() {
        return caso.sla(acceso.sesion());
    }
    
    @PostMapping("/api/incidencias/sla")
    public Object configurar(@RequestBody
    Map<String, Object> d) {
        return caso.configurarSla(acceso.sesion(), d);
    }
    
    @GetMapping("/api/incidencias/indicadores")
    public Object indicadores(@RequestParam
    Map<String, Object> d) {
        return caso.indicadores(acceso.sesion(), d);
    }
    
    @GetMapping("/api/incidencias/auditoria")
    public Object auditoria() {
        return caso.auditoria(acceso.sesion());
    }
    
    @GetMapping("/api/incidencias/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable
    long id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=incidencia-" + id + ".pdf").body(caso.pdf(acceso.sesion(), id));
    }
    
    @PostMapping("/internal/detalle")
    public Object internoDetalle(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.internoDetalle(d);
    }
    
    @PostMapping("/internal/ticket")
    public Object internoTicket(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.internoTicket(d);
    }
    
    @PostMapping("/internal/eventos")
    public Object evento(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.evento(d);
    }
}
@Component
class SLAScheduler {
    private final IncidenciasUseCase caso;
    
    SLAScheduler(IncidenciasUseCase caso) {
        this.caso = caso;
    }
    
    @Scheduled(fixedDelay = 30000)
    public void ejecutar() {
        caso.verificarSla();
    }
}
