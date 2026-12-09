package pe.edu.upt.sgitec.atenciones.infrastructure.persistence.adapter;

import pe.edu.upt.sgitec.atenciones.domain.model.*;
import pe.edu.upt.sgitec.atenciones.domain.ports.out.AtencionesRepositoryPort;
import pe.edu.upt.sgitec.atenciones.infrastructure.persistence.entity.*;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.JdbcAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.util.Map;

/** Adaptador de salida exclusivo de la base de datos de atenciones. */
@Repository
public class AtencionesJdbcAdapter extends JdbcAdapter implements AtencionesRepositoryPort {
    public AtencionesJdbcAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) throws IOException {
        super(jdbc, json);
    }

    @Override
    public AsignacionTecnica bloquearAsignacion(Map<String, Object> parametros) {
        return AsignacionTecnicaEntity.desdeFila(exigir("asignacion.id", parametros)).aModelo();
    }

    @Override
    public AtencionTecnica buscarAtencionAbierta(Map<String, Object> parametros) {
        var fila = buscar("atencion.abierta", parametros);
        return fila == null ? null : AtencionTecnicaEntity.desdeFila(fila).aModelo();
    }

    @Override
    public AtencionTecnica exigirAtencionAbierta(Map<String, Object> parametros) {
        return AtencionTecnicaEntity.desdeFila(exigir("atencion.abierta", parametros)).aModelo();
    }

    @Override
    public AtencionTecnica buscarAtencionPorClave(Map<String, Object> parametros) {
        var fila = buscar("atencion.clave", parametros);
        return fila == null ? null : AtencionTecnicaEntity.desdeFila(fila).aModelo();
    }

    @Override
    public Evidencia exigirEvidenciaActiva(Map<String, Object> parametros) {
        return EvidenciaEntity.desdeFila(exigir("evidencia.id", parametros)).aModelo();
    }
}
