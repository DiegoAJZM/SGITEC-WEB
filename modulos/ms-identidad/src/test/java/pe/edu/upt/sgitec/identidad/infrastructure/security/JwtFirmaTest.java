package pe.edu.upt.sgitec.identidad.infrastructure.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import pe.edu.upt.sgitec.comun.domain.Problema;

class JwtFirmaTest {
    @Test
    void verificar() throws Exception {
        var jwt = new Jwt("a".repeat(32), new ObjectMapper());
        var datos = jwt.verificar(jwt.crear(42, "sesion"));
        assertEquals(42L, datos.get("usuario"));
        assertEquals("sesion", datos.get("jti"));
    }
}
