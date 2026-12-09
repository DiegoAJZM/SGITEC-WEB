// SGITEC WEB - RestAdapter
package pe.edu.upt.sgitec.comun.infrastructure.client;

import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.ComunicacionPort;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

@Component
public class RestAdapter implements ComunicacionPort {
    private final ObjectMapper mapper;
    private final String secret;
    private final Map<String, String> urls;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    
    public RestAdapter(ObjectMapper mapper, @Value("${sgitec.internal-secret}")
    String secret, @Value("${sgitec.identity-url}")
    String identidad, @Value("${sgitec.inventario-url}")
    String inventario, @Value("${sgitec.incidencias-url}")
    String incidencias, @Value("${sgitec.atenciones-url}")
    String atenciones, @Value("${sgitec.ia-url}")
    String ia) {
        this.mapper = mapper;
        this.secret = secret;
        this.urls = Map.of("identidad", identidad, "inventario", inventario, "incidencias", incidencias, "atenciones", atenciones, "ia", ia);
    }
    
    private String ejecutar(String servicio, String ruta, Map<String, Object> datos) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(urls.get(servicio) + "/internal/" + ruta)).timeout(Duration.ofSeconds(servicio.equals("ia") ? 70 : 8)).header("Content-Type", "application/json").header("X-Internal-Secret", secret).POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(datos))).build();
            var res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 400) {
                if (res.statusCode() == 401 || res.statusCode() == 403 || res.statusCode() == 404 || res.statusCode() == 409 || res.statusCode() == 400) {
                    String msg = "Solicitud rechazada por " + servicio;
                    try {
                        msg = mapper.readTree(res.body()).path("error").asText(msg);
                    } catch (Exception ignored) {
                    }
                    throw new Problema(res.statusCode(), msg);
                }
                throw new Problema(503, "Servicio no disponible: " + servicio);
            }
            return res.body();
        } catch (Problema p) {
            throw p;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Problema(503, "Comunicación interrumpida");
        } catch (Exception e) {
            throw new Problema(503, "Servicio no disponible: " + servicio);
        }
    }
    
    public Map<String, Object> consultar(String s, String r, Map<String, Object> d) {
        try {
            return mapper.readValue(ejecutar(s, r, d), new TypeReference<Map<String, Object>>(){
            });
        } catch (Problema e) {
            throw e;
        } catch (Exception e) {
            throw new Problema(503, "Respuesta inválida: " + s);
        }
    }
    
    public List<Map<String, Object>> listar(String s, String r, Map<String, Object> d) {
        try {
            return mapper.readValue(ejecutar(s, r, d), new TypeReference<List<Map<String, Object>>>(){
            });
        } catch (Problema e) {
            throw e;
        } catch (Exception e) {
            throw new Problema(503, "Respuesta inválida: " + s);
        }
    }
}
