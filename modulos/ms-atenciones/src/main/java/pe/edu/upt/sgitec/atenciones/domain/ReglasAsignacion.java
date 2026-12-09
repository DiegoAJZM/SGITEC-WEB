package pe.edu.upt.sgitec.atenciones.domain;

import java.util.*;
public final class ReglasAsignacion {
    private ReglasAsignacion(){}
    public record Candidato(long afiliacion,long carga){}
    public static Optional<Candidato> elegir(List<Candidato> candidatos){
        return candidatos.stream().min(Comparator.comparingLong(Candidato::carga).thenComparingLong(Candidato::afiliacion));
    }
}
