package pe.edu.upt.sgitec.ia.domain.model;

import java.util.List;
public record ResultadoAnalisis(boolean disponible, String categoriaSugerida, String prioridadSugerida,
        List<String> posiblesCausas, List<String> recomendaciones, String mensaje, String proveedor) {
    public ResultadoAnalisis(boolean disponible, String categoriaSugerida, String prioridadSugerida,
            List<String> posiblesCausas, List<String> recomendaciones, String mensaje) {
        this(disponible, categoriaSugerida, prioridadSugerida, posiblesCausas, recomendaciones, mensaje, null);
    }
}
