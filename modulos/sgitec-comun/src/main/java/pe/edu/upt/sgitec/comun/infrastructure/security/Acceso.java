// SGITEC WEB - Acceso
package pe.edu.upt.sgitec.comun.infrastructure.security;

import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.ComunicacionPort;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class Acceso {
    private final HttpServletRequest req;
    private final ComunicacionPort remoto;
    private final String secreto;
    
    public Acceso(HttpServletRequest req, ComunicacionPort remoto, @Value("${sgitec.internal-secret}")
    String secreto) {
        this.req = req;
        this.remoto = remoto;
        this.secreto = secreto;
        if (secreto.length() < 32) throw new IllegalStateException("INTERNAL_SECRET demasiado corto");
    }
    
    public String token() {
        String a = req.getHeader("Authorization");
        if (a == null || !a.startsWith("Bearer ")) throw new Problema(401, "Inicia sesión");
        return a.substring(7);
    }
    
    public Sesion sesion(String... roles) {
        var v = remoto.consultar("identidad", "contexto", m("token", token()));
        var s = new Sesion(n(v, "idUsuario"), idOpt(v, "idEmpresa"), idOpt(v, "idAfiliacion"), req(v, "rol"));
        if (roles.length > 0) s.exigir(roles);
        return s;
    }
    
    public void interno() {
        String h = req.getHeader("X-Internal-Secret");
        if (h == null || !MessageDigest.isEqual(h.getBytes(StandardCharsets.UTF_8), secreto.getBytes(StandardCharsets.UTF_8))) throw new Problema(403, "Acceso interno requerido");
    }
}
