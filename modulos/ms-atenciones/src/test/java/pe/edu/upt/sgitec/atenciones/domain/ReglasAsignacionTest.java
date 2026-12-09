// SGITEC WEB - ReglasAsignacionTest
package pe.edu.upt.sgitec.atenciones.domain;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ReglasAsignacionTest {
    
    @Test
    void menorCargaYDesempate() {
        var c = List.of(new ReglasAsignacion.Candidato(10, 4), new ReglasAsignacion.Candidato(12, 1), new ReglasAsignacion.Candidato(11, 1));
        assertEquals(11, ReglasAsignacion.elegir(c).orElseThrow().afiliacion());
    }
    
    @Test
    void sinCandidatos() {
        assertTrue(ReglasAsignacion.elegir(List.of()).isEmpty());
    }
}
