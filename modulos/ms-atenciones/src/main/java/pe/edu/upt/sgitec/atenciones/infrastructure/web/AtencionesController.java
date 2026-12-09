// SGITEC WEB - AtencionesController
package pe.edu.upt.sgitec.atenciones.infrastructure.web;

import pe.edu.upt.sgitec.atenciones.domain.ports.in.AtencionesUseCase;
import pe.edu.upt.sgitec.comun.infrastructure.security.Acceso;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@RestController
public class AtencionesController {
    private final AtencionesUseCase caso;
    private final Acceso acceso;
    
    public AtencionesController(AtencionesUseCase caso, Acceso acceso) {
        this.caso = caso;
        this.acceso = acceso;
    }
    
    @GetMapping("/api/atenciones/asignaciones")
    public Object listar(@RequestParam(required = false)
    Long incidencia) {
        return caso.listar(acceso.sesion(), incidencia);
    }
    
    @PostMapping("/api/atenciones/asignaciones/{id}/iniciar")
    public Object iniciar(@PathVariable
    long id) {
        return caso.iniciar(acceso.sesion(), id);
    }
    
    @PostMapping("/api/atenciones/asignaciones/{id}/resultado")
    public Object registrar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.registrar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/atenciones/asignaciones/{id}/reasignar")
    public Object reasignar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.reasignar(acceso.sesion(), id, d);
    }
    
    @GetMapping("/api/atenciones/catalogos")
    public Object catalogo() {
        return caso.catalogo(acceso.sesion());
    }
    
    @PostMapping("/api/atenciones/catalogos/{id}/estado")
    public Object habilitar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.habilitar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/atenciones/evidencias")
    public Object adjuntar(@RequestParam
    long incidencia, @RequestParam(required = false)
    Long detalle, @RequestParam(required = false)
    Long atencion, @RequestParam
    MultipartFile archivo) throws java.io.IOException {
        return caso.adjuntar(acceso.sesion(), incidencia, detalle, atencion, Objects.toString(archivo.getOriginalFilename(), ""), archivo.getBytes());
    }
    
    @GetMapping("/api/atenciones/evidencias")
    public Object evidencias(@RequestParam
    long incidencia, @RequestParam(required = false)
    Long detalle) {
        return caso.evidencias(acceso.sesion(), incidencia, detalle);
    }
    
    @GetMapping("/api/atenciones/evidencias/{id}")
    public ResponseEntity<byte[]> descargar(@PathVariable
    long id) {
        var a = caso.descargar(acceso.sesion(), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(a.mime())).header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(a.nombre(), StandardCharsets.UTF_8).build().toString()).header("X-Content-Type-Options", "nosniff").body(a.contenido());
    }
    
    @PostMapping("/internal/eventos")
    public Object evento(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.evento(d);
    }
    
    @PostMapping("/internal/ticket")
    public Object ticket(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.ticket(d);
    }
    
    @PostMapping("/internal/carga")
    public Object carga(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.carga(d);
    }
    
    @PostMapping("/internal/auditoria")
    public Object audit(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.auditoriaInterna(id(d, "empresa"));
    }
}
