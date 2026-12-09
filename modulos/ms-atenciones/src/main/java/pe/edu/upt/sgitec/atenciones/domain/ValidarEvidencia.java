// SGITEC WEB - ValidarEvidencia
package pe.edu.upt.sgitec.atenciones.domain;

import java.util.Locale;
import pe.edu.upt.sgitec.comun.domain.Problema;

public final class ValidarEvidencia {
    
    private ValidarEvidencia() {
    }
    
    public static String mime(String nombre, byte[] b) {
        if (b.length == 0 || b.length > 5 * 1024 * 1024) throw Problema.invalido("Evidencia vacía o superior a 5 MB");
        String n = nombre.toLowerCase(Locale.ROOT);
        if (n.endsWith(".pdf") && b.length >= 5 && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-') return "application/pdf";
        if ((n.endsWith(".jpg") || n.endsWith(".jpeg")) && b.length >= 3 && (b[0] & 255) == 255 && (b[1] & 255) == 216 && (b[2] & 255) == 255) return "image/jpeg";
        if (n.endsWith(".png") && b.length >= 8 && (b[0] & 255) == 137 && b[1] == 80 && b[2] == 78 && b[3] == 71 && b[4] == 13 && b[5] == 10 && b[6] == 26 && b[7] == 10) return "image/png";
        throw Problema.invalido("Solo PDF, JPG y PNG con formato válido");
    }
}
