// SGITEC WEB - InventarioController
package pe.edu.upt.sgitec.inventario.infrastructure.web;

import pe.edu.upt.sgitec.inventario.domain.ports.in.InventarioUseCase;
import pe.edu.upt.sgitec.comun.infrastructure.security.Acceso;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@RestController
public class InventarioController {
    private final InventarioUseCase caso;
    private final Acceso acceso;
    
    public InventarioController(InventarioUseCase caso, Acceso acceso) {
        this.caso = caso;
        this.acceso = acceso;
    }
    
    @GetMapping("/api/inventario/ubicaciones")
    public Object ubicaciones() {
        return caso.ubicaciones(acceso.sesion());
    }
    
    @PostMapping("/api/inventario/ubicaciones")
    public Object crearU(@RequestBody
    Map<String, Object> d) {
        return caso.guardarUbicacion(acceso.sesion(), null, d);
    }
    
    @PutMapping("/api/inventario/ubicaciones/{id}")
    public Object editarU(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.guardarUbicacion(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/inventario/ubicaciones/{id}/estado")
    public Object estadoU(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.estadoUbicacion(acceso.sesion(), id, d);
    }
    
    @GetMapping("/api/inventario/activos")
    public Object activos(@RequestParam(required = false)
    Long ubicacion) {
        return caso.activos(acceso.sesion(), ubicacion);
    }
    
    @PostMapping("/api/inventario/activos")
    public Object crearA(@RequestBody
    Map<String, Object> d) {
        return caso.guardarActivo(acceso.sesion(), null, d);
    }
    
    @PutMapping("/api/inventario/activos/{id}")
    public Object editarA(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.guardarActivo(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/inventario/activos/{id}/estado")
    public Object estadoA(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.estadoActivo(acceso.sesion(), id, d);
    }
    
    @GetMapping("/api/inventario/catalogos")
    public Object catalogo() {
        return caso.catalogo(acceso.sesion());
    }
    
    @PostMapping("/api/inventario/catalogos/{id}/estado")
    public Object habilitar(@PathVariable
    long id, @RequestBody
    Map<String, Object> d) {
        return caso.habilitar(acceso.sesion(), id, d);
    }
    
    @PostMapping("/api/inventario/importar")
    public Object importar(@RequestParam
    MultipartFile archivo) throws java.io.IOException {
        return caso.importar(acceso.sesion(), archivo.getBytes(), Objects.toString(archivo.getOriginalFilename(), ""));
    }
    
    @GetMapping("/api/inventario/exportar")
    public ResponseEntity<byte[]> exportar() {
        return csv(caso.exportar(acceso.sesion()), "inventario.csv");
    }
    
    @GetMapping("/api/inventario/plantilla")
    public ResponseEntity<byte[]> plantilla() {
        return csv(caso.plantilla(acceso.sesion()), "plantilla_inventario.csv");
    }
    
    private ResponseEntity<byte[]> csv(byte[] data, String nombre) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombre).body(data);
    }
    
    @PostMapping("/internal/activos")
    public Object validar(@RequestBody
    Map<String, Object> d) {
        acceso.interno();
        return caso.validarActivos(d);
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
