// SGITEC WEB - ReglasIncidenciaTest
package pe.edu.upt.sgitec.incidencias.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReglasIncidenciaTest {
    
    @Test
    void prioridadSegunCategoriaYActivo() {
        assertEquals("BAJA", ReglasIncidencia.prioridad("PERIFERICOS", false));
        assertEquals("MEDIA", ReglasIncidencia.prioridad("SOFTWARE", false));
        assertEquals("ALTA", ReglasIncidencia.prioridad("RED", false));
        assertEquals("CRITICA", ReglasIncidencia.prioridad("PERIFERICOS", true));
    }
    
    @Test
    void resolverTodosLosDetalles() {
        assertEquals("EN_ATENCION", ReglasIncidencia.estado(3, 2, 0, 3, "EN_ATENCION"));
        assertEquals("RESUELTA", ReglasIncidencia.estado(3, 3, 0, 3, "EN_ATENCION"));
        assertEquals("REPORTADA", ReglasIncidencia.estado(3, 0, 1, 0, "REPORTADA"));
        assertEquals("ASIGNADA", ReglasIncidencia.estado(3, 0, 0, 0, "REPORTADA"));
    }
    
    @Test
    void noCancelarAtencionIniciada() {
        assertFalse(ReglasIncidencia.editable("EN_ATENCION"));
        assertTrue(ReglasIncidencia.editable("ASIGNADA"));
    }
}
