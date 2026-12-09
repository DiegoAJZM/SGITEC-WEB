package pe.edu.upt.sgitec.identidad.infrastructure.security;

import pe.edu.upt.sgitec.identidad.domain.ports.out.PasswordPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordAdapter implements PasswordPort {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String encode(String clave) { return encoder.encode(clave); }
    public boolean matches(String clave, String hash) { return encoder.matches(clave, hash); }
}
