// SGITEC WEB - IdentidadController
package pe.edu.upt.sgitec.identidad.infrastructure.web;

import pe.edu.upt.sgitec.identidad.domain.ports.in.IdentidadUseCase;
import pe.edu.upt.sgitec.comun.infrastructure.security.Acceso;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@RestController
public class IdentidadController {
    private final IdentidadUseCase caso;
    private final Acceso acceso;
    
    public IdentidadController(IdentidadUseCase caso, Acceso acceso) {
        this.caso = caso;
        this.acceso = acceso;
    }
    
    @PostMapping("/api/identidad/login")
    public Object login(@RequestBody
    Map<String, Object> d) {
        return caso.login(d);
    }
    
    @PostMapping("/api/identidad/solicitudes")
    public Object solicitar(@RequestBody
    Map<String, Object> d) {
        return caso.solicitar(d);
    }
    
    @PostMapping("/api/identidad/logout")
    public Object salir() {
        return caso.salir(acceso.token());
    }
    
    @GetMapping("/api/identidad/perfil")
    public Object perfil() {
        return caso.perfil(acceso.sesion());
    }
    
    @PutMapping("/api/identidad/apariencia")
    public Object apariencia(@RequestBody Map<String, Object> d) {
        return caso.guardarApariencia(acceso.sesion("ADMIN_EMPRESARIAL"), d);
    }

    @PostMapping("/api/identidad/perfil/whatsapp")
    public Object whatsapp(@RequestBody Map<String, Object> d) {
        return caso.whatsapp(acceso.sesion(), d);
    }

    @PostMapping("/internal/nombre")
    public Object nombre(@RequestBody Map<String, Object> d) {
        acceso.interno();
        return caso.nombreInterno(d);
    }

    @PostMapping("/api/identidad/perfil/clave")
    public Object clave(@RequestBody
    Map<String, Object> d) {
        return caso.cambiarClave(acceso.sesion(), acceso.token(), d);
    }
    
    @PostMapping("/api/identidad/perfil/empresa")
    public Object empresa(@RequestBody
    Map<String, Object> d) {
        return caso.cambiarEmpresa(acceso.sesion(), acceso.token(), d);
    }
    
    @GetMapping("/api/identidad/empresas")
    public Object empresas() {
        return caso.empresas(acceso.sesion());
    }
    
    @PostMapping("/api/identidad/solicitudes/{id}/resolver")
    public Object resolver(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.resolver(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/identidad/empresas/{id}/tipo")
    public Object tipoEmpresa(@PathVariable long id, @RequestBody Map<String, Object> d) {
        return caso.tipoEmpresa(acceso.sesion(), id, d);
    }

    @PostMapping("/api/identidad/empresas/{id}/estado")
    public Object estadoEmpresa(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.estadoEmpresa(acceso.sesion(), id, d);
    }
    
    @GetMapping("/api/identidad/personal")
    public Object personal() {
        return caso.personal(acceso.sesion());
    }
    
    @PostMapping("/api/identidad/personal")
    public Object guardar(@RequestBody
    Map<String, Object> d) {
        return caso.guardarPersonal(acceso.sesion(), null, d);
    }
    
    @PutMapping("/api/identidad/personal/{id}")
    public Object editar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.guardarPersonal(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/identidad/personal/{id}/estado")
    public Object estado(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.estadoPersonal(acceso.sesion(), id, d);
    }
    
    @GetMapping("/api/identidad/especialidades")
    public Object especialidades() {
        return caso.especialidades(acceso.sesion());
    }
    
    @GetMapping("/api/identidad/notificaciones")
    public Object notificaciones() {
        return caso.notificaciones(acceso.sesion());
    }
    
    @PostMapping("/api/identidad/notificaciones/{id}/leer")
    public Object leer(@PathVariable
    long id) {
        return caso.leer(acceso.sesion(), id);
    }
    
    @GetMapping("/api/identidad/auditoria")
    public Object auditoria() {
        return caso.auditoria(acceso.sesion("ADMIN_EMPRESARIAL"));
    }
    
    @PostMapping("/internal/contexto")
    public Object contexto(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.contexto(req(d, "token"));
    }
    
    @PostMapping("/internal/candidatos")
    public Object candidatos(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.candidatos(d);
    }
    
    @PostMapping("/internal/eventos")
    public Object evento(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.evento(d);
    }
    
    @PostMapping("/internal/auditoria")
    public Object audit(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.auditoriaInterna(id(d, "empresa"));
    }
}
