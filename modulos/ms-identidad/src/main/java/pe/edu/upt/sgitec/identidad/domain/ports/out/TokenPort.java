package pe.edu.upt.sgitec.identidad.domain.ports.out;

import java.util.Map;

public interface TokenPort {
    String crear(long usuario, String jti);
    Map<String, Object> verificar(String token);
}
