package pe.edu.upt.sgitec.incidencias.infrastructure.persistence.adapter;

import pe.edu.upt.sgitec.incidencias.domain.model.*;
import pe.edu.upt.sgitec.incidencias.domain.ports.out.IncidenciasRepositoryPort;
import pe.edu.upt.sgitec.incidencias.infrastructure.persistence.entity.*;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.JdbcAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Adaptador de salida exclusivo de la base de datos de incidencias. */
@Repository
public class IncidenciasJdbcAdapter extends JdbcAdapter implements IncidenciasRepositoryPort {
    public IncidenciasJdbcAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) throws IOException {
        super(jdbc, json);
    }

    @Override
    public Incidencia buscarIncidenciaPorClave(Map<String, Object> parametros) {
        var fila = buscar("inc.clave", parametros);
        return fila == null ? null : IncidenciaEntity.desdeFila(fila).aModelo();
    }

    @Override
    public Incidencia exigirIncidenciaPorClave(Map<String, Object> parametros) {
        return IncidenciaEntity.desdeFila(exigir("inc.clave", parametros)).aModelo();
    }

    @Override
    public TipoIncidencia exigirTipoPorCodigo(Map<String, Object> parametros) {
        return TipoIncidenciaEntity.desdeFila(exigir("tipo", parametros)).aModelo();
    }

    @Override
    public Prioridad exigirPrioridadPorCodigo(Map<String, Object> parametros) {
        return PrioridadEntity.desdeFila(exigir("prioridad", parametros)).aModelo();
    }

    @Override
    public Conformidad buscarUltimaConformidad(Map<String, Object> parametros) {
        var fila = buscar("conf.ultima", parametros);
        return fila == null ? null : ConformidadEntity.desdeFila(fila).aModelo();
    }

    @Override
    public List<DetalleIncidencia> listarDetalles(Map<String, Object> parametros) {
        return listar("det.listar", parametros).stream()
                .map(fila -> DetalleIncidenciaEntity.desdeFila(fila).aModelo()).toList();
    }
}
