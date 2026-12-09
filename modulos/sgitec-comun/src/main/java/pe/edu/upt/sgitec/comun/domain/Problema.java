// SGITEC WEB - Problema
package pe.edu.upt.sgitec.comun.domain;

public class Problema extends RuntimeException {
    private final int estado;
    
    public Problema(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }
    
    public int estado() {
        return estado;
    }
    
    public static Problema invalido(String texto) {
        return new Problema(400, texto);
    }
    
    public static Problema conflicto(String texto) {
        return new Problema(409, texto);
    }
}
