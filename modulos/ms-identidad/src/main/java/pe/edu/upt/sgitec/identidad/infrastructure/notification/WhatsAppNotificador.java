package pe.edu.upt.sgitec.identidad.infrastructure.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import pe.edu.upt.sgitec.identidad.domain.ports.out.IdentidadRepositoryPort;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Component
public class WhatsAppNotificador {
    private final IdentidadRepositoryPort db;
    private final ObjectMapper json;
    private final Environment env;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    public WhatsAppNotificador(IdentidadRepositoryPort db, ObjectMapper json, Environment env) {
        this.db=db; this.json=json; this.env=env;
    }
    private String cfg(String key) { return env.getProperty(key, ""); }
    @Scheduled(fixedDelay=5000)
    public void enviar() {
        if (!Boolean.parseBoolean(cfg("WHATSAPP_ENABLED")) || cfg("WHATSAPP_TOKEN").isBlank() || !cfg("WHATSAPP_PHONE_ID").matches("[0-9]+") || !cfg("WHATSAPP_GRAPH_VERSION").matches("v[0-9]+\\.[0-9]+") || cfg("WHATSAPP_TEMPLATE").isBlank()) return;
        var fila=db.buscar("whatsapp.tomar",m());
        if(fila==null) return;
        String clave=req(fila,"clave_evento");
        String estado="ERROR", resultado="Entrega no confirmada; revisar antes de reenviar";
        try {
            var contacto=db.buscar("whatsapp.contacto",m("empresa",n(fila,"id_empresa"),"usuario",n(fila,"id_usuario")));
            if(contacto==null) { estado="OMITIDO"; resultado="Contacto no autorizado"; }
            else {
                var parametros=List.of(Map.of("type","text","text",String.valueOf(n(fila,"id_incidencia"))),Map.of("type","text","text",req(fila,"estado_incidencia").toLowerCase(Locale.ROOT)));
                var plantilla=Map.of("name",cfg("WHATSAPP_TEMPLATE"),"language",Map.of("code",env.getProperty("WHATSAPP_LANGUAGE","es")),"components",List.of(Map.of("type","body","parameters",parametros)));
                var cuerpo=Map.of("messaging_product","whatsapp","to",req(contacto,"numero"),"type","template","template",plantilla);
                var request=HttpRequest.newBuilder(URI.create("https://graph.facebook.com/"+cfg("WHATSAPP_GRAPH_VERSION")+"/"+cfg("WHATSAPP_PHONE_ID")+"/messages")).timeout(Duration.ofSeconds(10)).header("Authorization","Bearer "+cfg("WHATSAPP_TOKEN")).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(cuerpo))).build();
                var respuesta=http.send(request,HttpResponse.BodyHandlers.discarding());
                if(respuesta.statusCode()/100==2) { estado="ENVIADO"; resultado="Aceptado por Meta"; }
                else resultado="HTTP "+respuesta.statusCode();
            }
        } catch(InterruptedException ex) { Thread.currentThread().interrupt(); }
          catch(Exception ex) { /* No registrar credenciales ni datos personales. */ }
        db.cambiar("whatsapp.resultado",m("clave",clave,"estado",estado,"resultado",resultado));
    }
}
