package pe.edu.upt.sgitec.identidad.domain.ports.out;

public interface PasswordPort {
    String encode(String clave);
    boolean matches(String clave, String hash);
}
