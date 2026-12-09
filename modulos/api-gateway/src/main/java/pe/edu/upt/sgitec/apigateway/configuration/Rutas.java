// SGITEC WEB - Rutas
package pe.edu.upt.sgitec.apigateway.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

@Configuration
public class Rutas {
    
    @Bean
    RouteLocator rutasGateway(RouteLocatorBuilder b, @Value("${IDENTIDAD_URL:http://localhost:8081}")
    String identidad, @Value("${INVENTARIO_URL:http://localhost:8082}")
    String inventario, @Value("${INCIDENCIAS_URL:http://localhost:8083}")
    String incidencias, @Value("${ATENCIONES_URL:http://localhost:8084}")
    String atenciones, @Value("${IA_URL:http://localhost:8085}")
    String ia, @Value("${FRONTEND_URL:http://localhost:8090}")
    String frontend) {
        return b.routes()
                .route("identidad", (r)->r.path("/api/identidad/**").filters((f)->f.removeRequestHeader("X-Internal-Secret")).uri(identidad))
                .route("inventario", (r)->r.path("/api/inventario/**").filters((f)->f.removeRequestHeader("X-Internal-Secret")).uri(inventario))
                .route("incidencias", (r)->r.path("/api/incidencias", "/api/incidencias/**").filters((f)->f.removeRequestHeader("X-Internal-Secret")).uri(incidencias))
                .route("atenciones", (r)->r.path("/api/atenciones/**").filters((f)->f.removeRequestHeader("X-Internal-Secret")).uri(atenciones))
                .route("ia", (r)->r.path("/api/ia/estado").filters(f -> f.removeRequestHeader("X-Internal-Secret")).uri(ia))
                .route("web", (r)->r.path("/", "/css/**", "/js/**", "/img/**", "/favicon.ico").uri(frontend))
                .build();
    }
}
