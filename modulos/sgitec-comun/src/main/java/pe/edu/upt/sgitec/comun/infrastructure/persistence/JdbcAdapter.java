// SGITEC WEB - JdbcAdapter
package pe.edu.upt.sgitec.comun.infrastructure.persistence;

import pe.edu.upt.sgitec.comun.domain.ports.out.RepositorioPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.postgresql.util.PGobject;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import java.util.*;
import java.io.*;

public abstract class JdbcAdapter implements RepositorioPort {
    private final NamedParameterJdbcTemplate jdbc;
    private final ObjectMapper json;
    private final Properties consultas = new Properties();
    
    public JdbcAdapter(NamedParameterJdbcTemplate jdbc, ObjectMapper json) throws IOException {
        this.jdbc = jdbc;
        this.json = json;
        try (var in = getClass().getResourceAsStream("/queries.properties");) {
            if (in == null) throw new IOException("Falta queries.properties");
            consultas.load(new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        }
    }
    
    private String sql(String k) {
        String s = consultas.getProperty(k);
        if (s == null) throw new IllegalArgumentException("Operación sin SQL: " + k);
        return s;
    }
    
    public List<Map<String, Object>> listar(String op, Map<String, Object> p) {
        return jdbc.queryForList(sql(op), p).stream().map((r)->{
            Map<String, Object> m = new LinkedHashMap<>(r);
            m.replaceAll((k,v)->convertir(v));
            return m;
        }).toList();
    }
    
    private Object convertir(Object v) {
        if (v instanceof PGobject p && ("jsonb".equals(p.getType()) || "json".equals(p.getType()))) try {
            return json.readTree(p.getValue());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return v;
    }
    
    public int cambiar(String op, Map<String, Object> p) {
        return jdbc.update(sql(op), p);
    }
}
