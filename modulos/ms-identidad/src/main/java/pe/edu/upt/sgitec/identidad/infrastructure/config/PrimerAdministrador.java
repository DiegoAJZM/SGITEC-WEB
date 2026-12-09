// SGITEC WEB - PrimerAdministrador
package pe.edu.upt.sgitec.identidad.infrastructure.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class PrimerAdministrador implements ApplicationRunner {
    private final RepositorioPort db;
    private final String email;
    private final String clave;
    
    public PrimerAdministrador(RepositorioPort db, @Value("${BOOTSTRAP_ADMIN_EMAIL:}")
    String email, @Value("${BOOTSTRAP_ADMIN_PASSWORD:}")
    String clave) {
        this.db = db;
        this.email = email;
        this.clave = clave;
    }
    
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (db.buscar("admin.existe", m()) != null) return;
        if (email.isBlank() || clave.length() < 12 || clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) throw new IllegalStateException("Base sin superadministrador. Configura BOOTSTRAP_ADMIN_EMAIL y BOOTSTRAP_ADMIN_PASSWORD (mínimo 12 caracteres)");
        long id = db.insertar("usuario.crear", m("nombre", "Super", "apellido", "Administrador", "login", email, "correo", email, "hash", new BCryptPasswordEncoder(12).encode(clave), "documento", null));
        db.cambiar("admin.rol", m("usuario", id));
    }
}
