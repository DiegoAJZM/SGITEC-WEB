// SGITEC WEB - ValidarEvidenciaTest
package pe.edu.upt.sgitec.atenciones.domain;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import pe.edu.upt.sgitec.comun.domain.Problema;
import static org.junit.jupiter.api.Assertions.*;

class ValidarEvidenciaTest {
    
    @Test
    void pdfValido() {
        assertEquals("application/pdf", ValidarEvidencia.mime("informe.pdf", "%PDF-1.7".getBytes(StandardCharsets.UTF_8)));
    }
    
    @Test
    void rechazaExtensionFalsa() {
        assertThrows(Problema.class, ()->ValidarEvidencia.mime("falso.png", "hola".getBytes(StandardCharsets.UTF_8)));
    }
    
    @Test
    void rechazaTamano() {
        assertThrows(Problema.class, ()->ValidarEvidencia.mime("grande.pdf", new byte[5 * 1024 * 1024 + 1]));
    }
}
