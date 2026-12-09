// SGITEC WEB - Errores
package pe.edu.upt.sgitec.comun.infrastructure.web;

import pe.edu.upt.sgitec.comun.domain.Problema;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.Map;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class Errores {
    
    @ExceptionHandler(Problema.class)
    public ResponseEntity<?> problema(Problema e) {
        return ResponseEntity.status(e.estado()).body(Map.of("error", e.getMessage()));
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> integridad() {
        return ResponseEntity.status(409).body(Map.of("error", "Datos duplicados o referencias inválidas"));
    }
    
    @ExceptionHandler({MaxUploadSizeExceededException.class, org.springframework.http.converter.HttpMessageNotReadableException.class, org.springframework.web.bind.MissingServletRequestParameterException.class})
    public ResponseEntity<?> datos(Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", "Solicitud o archivo inválido"));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> error(Exception e) {
        LoggerFactory.getLogger(Errores.class).error("Error procesando solicitud", e);
        return ResponseEntity.status(500).body(Map.of("error", "No se pudo completar la operación"));
    }
}
