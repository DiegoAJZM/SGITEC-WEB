package pe.edu.upt.sgitec.identidad.infrastructure.persistence.adapter;

import pe.edu.upt.sgitec.identidad.domain.model.*;
import pe.edu.upt.sgitec.identidad.domain.ports.out.IdentidadRepositoryPort;
import pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity.*;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.JdbcAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.util.Map;

/** Adaptador de salida exclusivo de la base de datos de identidad. */
@Repository
public class IdentidadJdbcAdapter extends JdbcAdapter implements IdentidadRepositoryPort {
    public IdentidadJdbcAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) throws IOException {
        super(jdbc, json);
    }

    @Override
    public Usuario buscarUsuarioPorLogin(Map<String, Object> parametros) {
        var fila = buscar("usuario.login", parametros);
        return fila == null ? null : UsuarioEntity.desdeFila(fila).aModelo();
    }

    @Override
    public SolicitudEmpresa bloquearSolicitudPendiente(Map<String, Object> parametros) {
        return SolicitudEmpresaEntity.desdeFila(exigir("solicitud.lock", parametros)).aModelo();
    }

    @Override
    public Empresa bloquearEmpresaGestionable(Map<String, Object> parametros) {
        return EmpresaEntity.desdeFila(exigir("empresa.activa", parametros)).aModelo();
    }
}
