package pe.edu.upt.sgitec.inventario.infrastructure.persistence.adapter;

import pe.edu.upt.sgitec.inventario.domain.model.*;
import pe.edu.upt.sgitec.inventario.domain.ports.out.InventarioRepositoryPort;
import pe.edu.upt.sgitec.inventario.infrastructure.persistence.entity.*;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.JdbcAdapter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.util.Map;

/** Adaptador de salida exclusivo de la base de datos de inventario. */
@Repository
public class InventarioJdbcAdapter extends JdbcAdapter implements InventarioRepositoryPort {
    public InventarioJdbcAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) throws IOException {
        super(jdbc, json);
    }

    @Override
    public Ubicacion bloquearUbicacion(Map<String, Object> parametros) {
        return UbicacionEntity.desdeFila(exigir("ubicacion.lock", parametros)).aModelo();
    }

    @Override
    public ActivoTecnologico bloquearActivo(Map<String, Object> parametros) {
        return ActivoTecnologicoEntity.desdeFila(exigir("activo.lock", parametros)).aModelo();
    }

    @Override
    public Ubicacion exigirUbicacionPorCodigo(Map<String, Object> parametros) {
        return UbicacionEntity.desdeFila(exigir("ubicacion.codigo", parametros)).aModelo();
    }

    @Override
    public Ubicacion buscarUbicacionPorCodigo(Map<String, Object> parametros) {
        var fila = buscar("ubicacion.codigo", parametros);
        return fila == null ? null : UbicacionEntity.desdeFila(fila).aModelo();
    }
}
