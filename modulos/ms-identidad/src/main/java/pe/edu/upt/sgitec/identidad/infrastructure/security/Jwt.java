// SGITEC WEB - Jwt
package pe.edu.upt.sgitec.identidad.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import pe.edu.upt.sgitec.comun.domain.Problema;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class Jwt implements pe.edu.upt.sgitec.identidad.domain.ports.out.TokenPort {
    private final byte[] secret;
    private final ObjectMapper json;
    
    public Jwt(@Value("${sgitec.jwt-secret}")
    String secret, ObjectMapper json) {
        if (secret.length() < 32) throw new IllegalStateException("JWT_SECRET insuficiente");
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.json = json;
    }
    
    private String b64(byte[] b) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
    
    private byte[] firmar(String v) throws Exception {
        Mac m = Mac.getInstance("HmacSHA256");
        m.init(new SecretKeySpec(secret, "HmacSHA256"));
        return m.doFinal(v.getBytes(StandardCharsets.UTF_8));
    }
    
    public String crear(long usuario, String jti) {
        try {
            String p = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8)) + "." + b64(json.writeValueAsBytes(m("sub", Long.toString(usuario), "jti", jti, "iss", "sgitec-identidad", "exp", Instant.now().plusSeconds(28800).getEpochSecond())));
            return p + "." + b64(firmar(p));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
    
    public Map<String, Object> verificar(String token) {
        try {
            String[] p = token.split("\\.");
            if (p.length != 3 || !MessageDigest.isEqual(firmar(p[0] + "." + p[1]), Base64.getUrlDecoder().decode(p[2]))) throw new Exception();
            var h = json.readTree(Base64.getUrlDecoder().decode(p[0]));
            var c = json.readTree(Base64.getUrlDecoder().decode(p[1]));
            if (!h.path("alg").asText().equals("HS256") || !c.path("iss").asText().equals("sgitec-identidad") || c.path("exp").asLong() <= Instant.now().getEpochSecond()) throw new Exception();
            return m("usuario", Long.parseLong(c.path("sub").asText()), "jti", c.path("jti").asText());
        } catch (Exception e) {
            throw new Problema(401, "Sesión inválida o expirada");
        }
    }
}
