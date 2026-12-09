package pe.edu.upt.sgitec.apigateway.configuration;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
@Component
public class FiltroJwt implements GlobalFilter, Ordered {
 private final JwtGateway jwt;
 public FiltroJwt(JwtGateway jwt){this.jwt=jwt;}
 public int getOrder(){return -100;}
 public Mono<Void> filter(ServerWebExchange ex, GatewayFilterChain chain){
  String path=ex.getRequest().getPath().value();
  String method=ex.getRequest().getMethod().name();
  if(!path.startsWith("/api/") || (method.equals("POST") && (path.equals("/api/identidad/login") || path.equals("/api/identidad/solicitudes")))) return chain.filter(ex);
  try {String a=ex.getRequest().getHeaders().getFirst("Authorization"); if(a==null||!a.startsWith("Bearer "))throw new IllegalArgumentException(); jwt.verificar(a.substring(7));}
  catch(Exception e){ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);return ex.getResponse().setComplete();}
  return chain.filter(ex);
 }
}
