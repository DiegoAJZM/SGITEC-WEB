// SGITEC WEB - Jwt
package pe.edu.upt.sgitec.apigateway.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;



@Component
public class JwtGateway {
    private final byte[] secret;
    private final ObjectMapper json;
    
    public JwtGateway(@Value("${sgitec.jwt-secret}")
    String secret, ObjectMapper json) {
        if (secret.length() < 32) throw new IllegalStateException("JWT_SECRET insuficiente");
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.json = json;
    }
    
    private byte[] firmar(String v) throws Exception {
        Mac m = Mac.getInstance("HmacSHA256");
        m.init(new SecretKeySpec(secret, "HmacSHA256"));
        return m.doFinal(v.getBytes(StandardCharsets.UTF_8));
    }
    
    public Map<String, Object> verificar(String token) {
        try {
            String[] p = token.split("\\.");
            if (p.length != 3 || !MessageDigest.isEqual(firmar(p[0] + "." + p[1]), Base64.getUrlDecoder().decode(p[2]))) throw new Exception();
            var h = json.readTree(Base64.getUrlDecoder().decode(p[0]));
            var c = json.readTree(Base64.getUrlDecoder().decode(p[1]));
            if (!h.path("alg").asText().equals("HS256") || !c.path("iss").asText().equals("sgitec-identidad") || c.path("exp").asLong() <= Instant.now().getEpochSecond()) throw new Exception();
            long usuario = Long.parseLong(c.path("sub").asText());
            String jti = c.path("jti").asText();
            if (usuario <= 0 || jti.isBlank()) throw new IllegalArgumentException();
            return Map.of("usuario", usuario, "jti", jti);
        } catch (Exception e) {
            throw new IllegalArgumentException("Sesión inválida o expirada");
        }
    }
}
