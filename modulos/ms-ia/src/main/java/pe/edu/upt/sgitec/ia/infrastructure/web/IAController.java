// SGITEC WEB - IAController
package pe.edu.upt.sgitec.ia.infrastructure.web;

import pe.edu.upt.sgitec.ia.domain.ports.in.AnalizarIncidenciaUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import pe.edu.upt.sgitec.ia.domain.model.SolicitudAnalisis;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@RestController
public class IAController {
    private final AnalizarIncidenciaUseCase caso;
    private final String secreto;
    
    public IAController(AnalizarIncidenciaUseCase caso, @Value("${sgitec.internal-secret}")
    String secreto) {
        this.caso = caso;
        this.secreto = secreto;
    }
    
    @GetMapping("/api/ia/estado")
    public Object estado() {
        return caso.analizar(new SolicitudAnalisis(null));
    }
    
    @PostMapping("/internal/analizar")
    public Object analizar(@RequestHeader("X-Internal-Secret")
    String h, @RequestBody
    SolicitudAnalisis datos) {
        if (!MessageDigest.isEqual(h.getBytes(StandardCharsets.UTF_8), secreto.getBytes(StandardCharsets.UTF_8))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return caso.analizar(datos);
    }
}
