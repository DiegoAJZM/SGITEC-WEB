// SGITEC WEB - ReglasIncidencia
package pe.edu.upt.sgitec.incidencias.domain;

import java.util.*;

public final class ReglasIncidencia {
    
    private ReglasIncidencia() {
    }
    
    public static String prioridad(String categoria, boolean critico) {
        if (critico) return "CRITICA";
        return switch (categoria) {
        case "PERIFERICOS" -> "BAJA";
        case "SOFTWARE" -> "MEDIA";
        case "HARDWARE", "RED", "ENERGIA" -> "ALTA";
        default -> throw new IllegalArgumentException("Categoría desconocida");
        };
    }
    
    public static String estado(long total, long resueltas, long pendientes, long iniciadas, String anterior) {
        if (total > 0 && resueltas == total) return "RESUELTA";
        if (iniciadas > 0 || anterior.equals("EN_ATENCION")) return "EN_ATENCION";
        return pendientes == 0 && total > 0 ? "ASIGNADA" : "REPORTADA";
    }
    
    public static boolean editable(String estado) {
        return Set.of("REPORTADA", "ASIGNADA").contains(estado);
    }
}
