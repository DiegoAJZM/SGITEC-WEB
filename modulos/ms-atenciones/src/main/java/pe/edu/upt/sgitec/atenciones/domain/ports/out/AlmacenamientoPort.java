// SGITEC WEB - AlmacenamientoPort
package pe.edu.upt.sgitec.atenciones.domain.ports.out;

public interface AlmacenamientoPort {
    
    String guardar(byte[] bytes);
    
    byte[] recuperar(String clave);
    
    void eliminar(String clave);
}
